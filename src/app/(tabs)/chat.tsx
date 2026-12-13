import React, { ComponentRef, useEffect, useRef, useState } from 'react';
import {
  Image,
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { useRouter } from 'expo-router';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { SUGGESTED_CHAT_QUESTIONS } from '@/constants/config';
import { LocalImages } from '@/constants/assets';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { findSeedRecipeByName } from '@/data/seedRecipes';
import { sendChatToAssistant } from '@/services/aiService';
import { fetchRecipeOnlineImage } from '@/services/imageSearchService';
import { generateRecipeFromDish } from '@/services/recipeService';
import { ApiError } from '@/services/api';
import {
  ChatErrorKind,
  ChatMessageRecord,
  ChatRecipeRecommendation,
  Recipe,
} from '@/types';
import { formatPHP, formatRelativeDate } from '@/utils/formatting';
import {
  AppButton,
  AppDialog,
  AppInput,
  AssistantTypingBubble,
  CalloutCard,
  ChatMessageBubble,
  FilterChip,
  Icon,
  ImageAttributionNote,
  ListRow,
  RecipeImagePlaceholder,
  TopBar,
  VideoRecommendationCard,
} from '@/components';

function mapApiErrorToChatError(err: unknown): { kind: ChatErrorKind; message: string } {
  if (err instanceof ApiError) {
    if (err.code === 'NETWORK_UNAVAILABLE' || err.code === 'BACKEND_UNAVAILABLE') {
      return {
        kind: 'offline',
        message: 'Connect to the internet and try again. You can still browse saved recipes.',
      };
    }
    if (err.code === 'AI_NOT_CONFIGURED') {
      return {
        kind: 'config',
        message:
          'The AI cooking assistant requires server credentials to be configured. You can retry once enabled or browse offline recipes.',
      };
    }
    if (err.code === 'RATE_LIMITED') {
      return {
        kind: 'rate-limit',
        message: 'The assistant is busy right now. Wait a moment and tap Retry.',
      };
    }
    if (err.code === 'TIMEOUT') {
      return {
        kind: 'timeout',
        message: 'The request timed out. Your question is still here — tap Retry to send again.',
      };
    }
    return {
      kind: 'error',
      message: 'Your question is still here. Try sending it again.',
    };
  }
  return {
    kind: 'error',
    message: 'Your question is still here. Try sending it again.',
  };
}

function isRecipeQuery(text: string): boolean {
  return /\b(recipe|cook|make|adobo|sinigang|pancit|meal|dinner|lunch|breakfast|ulam|₱|budget|under)\b/i.test(
    text
  );
}

function checkRecommendationAllergies(
  rec: ChatRecipeRecommendation,
  userAllergies: string[]
): string[] {
  const cleaned = userAllergies
    .map((a) => a.trim())
    .filter((a) => a.length > 0 && a.toLowerCase() !== 'none');
  if (cleaned.length === 0) return [];
  const haystack = [
    ...(rec.allergens || []),
    ...(rec.ingredientPreview || []),
    rec.dishName,
    rec.description,
  ]
    .join(' ')
    .toLowerCase();
  return cleaned.filter((allergy) => haystack.includes(allergy.toLowerCase()));
}

/**
 * Exact Figma AI Cooking Assistant (Section 07, nodes 2:63, 2:64, 2:65, 2:67, 2:69, 2:71,
 * 2:73, 2:75, 2:77, 2:79, 2:81).
 */
export default function ChatScreen() {
  const { colors } = useTheme();
  const { profile, preferences } = useProfile();
  const {
    t,
    activeConversationId,
    chatConversations,
    chatMessages,
    activeRecipe,
    savedRecipes,
    scanHistory,
    addChatMessage,
    removeChatMessage,
    attachRecipeToChatMessage,
    startNewConversation,
    selectConversation,
    saveRecipe,
    setActiveRecipe,
    triggerHaptic,
  } = useApp();
  const router = useRouter();
  const insets = useSafeAreaInsets();
  const scrollRef = useRef<ComponentRef<typeof ScrollView>>(null);
  const sendingRef = useRef(false);
  const imageLookupInFlightRef = useRef<Set<string>>(new Set());

  const [draft, setDraft] = useState('');
  const [sending, setSending] = useState(false);
  const [loadingMode, setLoadingMode] = useState<'typing' | 'loading'>('typing');
  const [openingRecipeDish, setOpeningRecipeDish] = useState<string | null>(null);
  const [loadingImageIds, setLoadingImageIds] = useState<Record<string, boolean>>({});
  const [failedThumbIds, setFailedThumbIds] = useState<Record<string, boolean>>({});
  const [menuOpen, setMenuOpen] = useState(false);
  const [historyOpen, setHistoryOpen] = useState(false);

  // Asynchronously resolve real online dish photos for AI recommendation cards without blocking chat text
  useEffect(() => {
    let active = true;
    for (const msg of chatMessages) {
      const rec = msg.recommendedRecipe;
      if (!rec || msg.error) continue;
      if (rec.imageMeta?.imageUrl || rec.recipe?.imageUri || rec.imageLookupStatus === 'not_found') {
        continue;
      }
      if (imageLookupInFlightRef.current.has(msg.id)) continue;

      imageLookupInFlightRef.current.add(msg.id);
      setLoadingImageIds((prev) => ({ ...prev, [msg.id]: true }));

      fetchRecipeOnlineImage({
        dishName: rec.dishName,
        ingredients: rec.ingredientPreview,
        category: rec.category,
        language: preferences.language,
      })
        .then(async (meta) => {
          const updatedRec: ChatRecipeRecommendation = {
            ...rec,
            imageMeta: meta,
            imageLookupStatus: meta ? 'found' : 'not_found',
          };
          await attachRecipeToChatMessage(msg.id, updatedRec);
        })
        .catch(() => {
          // Leave lookup unresolved on transient network errors so revisit can retry
        })
        .finally(() => {
          imageLookupInFlightRef.current.delete(msg.id);
          if (active) {
            setLoadingImageIds((prev) => {
              const copy = { ...prev };
              delete copy[msg.id];
              return copy;
            });
          }
        });
    }
    return () => {
      active = false;
    };
  }, [chatMessages, preferences.language, attachRecipeToChatMessage]);

  const scrollToEnd = () => {
    setTimeout(() => scrollRef.current?.scrollToEnd({ animated: true }), 80);
  };

  const requestAssistantReply = async (
    prompt: string,
    priorHistory: ChatMessageRecord[],
    conversationId: string
  ) => {
    sendingRef.current = true;
    setSending(true);
    setLoadingMode(isRecipeQuery(prompt) ? 'loading' : 'typing');
    scrollToEnd();

    try {
      const response = await sendChatToAssistant({
        message: prompt,
        history: priorHistory,
        context: {
          nickname: profile.nickname,
          cookingExperience: profile.cookingExperience,
          dietaryPreferences: preferences.dietaryPreferences,
          allergies: preferences.allergies,
          language: preferences.language,
          defaultServings: preferences.defaultServings,
          currentRecipe: activeRecipe,
        },
      });

      const assistantMsg: ChatMessageRecord = {
        id: `ai-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
        conversationId,
        sender: 'assistant',
        message: response.reply,
        recommendedRecipe: response.recommendedRecipe || null,
        videoSuggestion: response.videoSuggestion || null,
        status: 'sent',
        createdAt: new Date().toISOString(),
      };
      await addChatMessage(assistantMsg);
      triggerHaptic('success');
      scrollToEnd();
    } catch (err) {
      const mapped = mapApiErrorToChatError(err);
      await addChatMessage({
        id: `err-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
        conversationId,
        sender: 'assistant',
        message: mapped.message,
        status: 'failed',
        error: true,
        errorKind: mapped.kind,
        retryPrompt: prompt,
        createdAt: new Date().toISOString(),
      });
      triggerHaptic('error');
      scrollToEnd();
    } finally {
      sendingRef.current = false;
      setSending(false);
    }
  };

  const handleSend = async (promptText?: string) => {
    const text = (promptText ?? draft).trim();
    if (!text || sendingRef.current) return;

    triggerHaptic('light');
    if (!promptText) setDraft('');

    const priorHistory = chatMessages.filter((m) => !m.error);
    const userMsg: ChatMessageRecord = {
      id: `user-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
      conversationId: activeConversationId,
      sender: 'user',
      message: text,
      status: 'sent',
      createdAt: new Date().toISOString(),
    };
    await addChatMessage(userMsg);
    await requestAssistantReply(text, priorHistory, activeConversationId);
  };

  /**
   * Retries ONLY the failed AI request without duplicating the preserved user message.
   */
  const handleRetryFailed = async (errorMsg: ChatMessageRecord) => {
    if (sendingRef.current || !errorMsg.retryPrompt) return;
    triggerHaptic('light');

    const errorIdx = chatMessages.findIndex((m) => m.id === errorMsg.id);
    const precedingCompleted = (errorIdx >= 0 ? chatMessages.slice(0, errorIdx) : chatMessages).filter(
      (m) => !m.error
    );
    // Drop the trailing user message that matches retryPrompt so it isn't sent twice in history
    const priorHistory =
      precedingCompleted.length > 0 &&
      precedingCompleted[precedingCompleted.length - 1].sender === 'user' &&
      precedingCompleted[precedingCompleted.length - 1].message.trim() ===
        errorMsg.retryPrompt.trim()
        ? precedingCompleted.slice(0, -1)
        : precedingCompleted;

    await removeChatMessage(errorMsg.id);
    await requestAssistantReply(errorMsg.retryPrompt, priorHistory, activeConversationId);
  };

  const findExistingLocalRecipe = (rec: ChatRecipeRecommendation): Recipe | undefined => {
    if (rec.recipe) return rec.recipe;
    if (rec.recipeId) {
      const bySavedId = savedRecipes.find((s) => s.id === rec.recipeId);
      if (bySavedId) return bySavedId.recipeData;
      const byScanId = scanHistory.find((h) => h.recipeData?.id === rec.recipeId);
      if (byScanId?.recipeData) return byScanId.recipeData;
    }
    const lower = rec.dishName.toLowerCase();
    const bySavedName = savedRecipes.find((s) => s.dishName.toLowerCase() === lower);
    if (bySavedName) return bySavedName.recipeData;
    const byScanName = scanHistory.find(
      (h) => h.recipeData && h.recipeData.dishName.toLowerCase() === lower
    );
    if (byScanName?.recipeData) return byScanName.recipeData;
    return undefined;
  };

  const handleOpenRecommendedRecipe = async (
    msg: ChatMessageRecord,
    rec: ChatRecipeRecommendation
  ) => {
    if (openingRecipeDish) return;
    triggerHaptic('light');

    // 1. Check already-attached or SQLite-stored recipe first (preserving verified online dish image)
    const existing = findExistingLocalRecipe(rec);
    if (existing) {
      const resolvedExisting: Recipe =
        !existing.imageUri && rec.imageMeta?.imageUrl
          ? {
              ...existing,
              imageUri: rec.imageMeta.imageUrl,
              imageAttribution: rec.imageMeta,
            }
          : existing;
      if (resolvedExisting !== existing) {
        await saveRecipe(resolvedExisting);
      }
      setActiveRecipe(resolvedExisting);
      router.push({ pathname: '/recipe/[id]', params: { id: resolvedExisting.id } });
      return;
    }

    // 2. Generate, validate, persist to SQLite (with the exact online photo & attribution), and link to chat message
    setOpeningRecipeDish(rec.dishName);
    try {
      const generated = await generateRecipeFromDish({
        dishName: rec.dishName,
        recognitionDescription: rec.description,
        servings: rec.servings || preferences.defaultServings || 4,
        cookingExperience: profile.cookingExperience,
        dietaryPreferences: preferences.dietaryPreferences,
        allergies: preferences.allergies,
        language: preferences.language,
        visibleIngredients: rec.ingredientPreview,
        imageUri: rec.imageMeta?.imageUrl,
        imageAttribution: rec.imageMeta ?? null,
      });
      await saveRecipe(generated);
      await attachRecipeToChatMessage(msg.id, {
        ...rec,
        recipeId: generated.id,
        recipe: generated,
      });
      setActiveRecipe(generated);
      triggerHaptic('success');
      router.push({ pathname: '/recipe/[id]', params: { id: generated.id } });
    } catch (err) {
      // Only offer an exact matching offline seed recipe if backend is unavailable
      const exactSeed = findSeedRecipeByName(rec.dishName);
      if (exactSeed) {
        setActiveRecipe(exactSeed);
        router.push({ pathname: '/recipe/[id]', params: { id: exactSeed.id } });
        return;
      }
      const mapped = mapApiErrorToChatError(err);
      await addChatMessage({
        id: `err-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
        conversationId: activeConversationId,
        sender: 'assistant',
        message: `Could not load full recipe for ${rec.dishName}. ${mapped.message}`,
        status: 'failed',
        error: true,
        errorKind: mapped.kind,
        createdAt: new Date().toISOString(),
      });
      triggerHaptic('error');
      scrollToEnd();
    } finally {
      setOpeningRecipeDish(null);
    }
  };

  const pastConversations = chatConversations.filter(
    (c) => c.id !== activeConversationId && c.messageCount > 0
  );

  return (
    <KeyboardAvoidingView
      style={[styles.root, { backgroundColor: colors.bg, paddingTop: insets.top }]}
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      keyboardVerticalOffset={0}
    >
      <TopBar
        variant="tab"
        title={t.chat.header}
        showLogoRight
        rightIcon="more"
        rightAccessibilityLabel="Conversation options"
        onRightPress={() => setMenuOpen(true)}
      />

      <ScrollView
        ref={scrollRef}
        style={styles.flex}
        contentContainerStyle={styles.scrollContent}
        keyboardShouldPersistTaps="handled"
        showsVerticalScrollIndicator={false}
        onContentSizeChange={() => {
          if (chatMessages.length > 0) {
            scrollRef.current?.scrollToEnd({ animated: true });
          }
        }}
      >
        {/* Assistant Identity Block (exact Figma nodes 2:63 / 2:64) */}
        <View style={styles.identityRow}>
          <View style={[styles.sparkBadge, { backgroundColor: colors.tint }]}>
            <Icon name="spark" size={26} color={colors.accent} />
          </View>
          <View style={styles.identityCopy}>
            <Text style={[Typography.calloutTitle, { color: colors.accent }]}>
              {t.chat.assistantTag}
            </Text>
            <Text style={[Typography.bannerTitle, { color: colors.ink }]}>
              {t.chat.assistantTitle}
            </Text>
          </View>
        </View>

        {/* Active Recipe Context Pill when user came from a recipe */}
        {activeRecipe ? (
          <View style={styles.contextWrap}>
            <FilterChip label={`Context: ${activeRecipe.dishName}`} selected />
          </View>
        ) : null}

        {/* Welcome Bubble */}
        <ChatMessageBubble speaker="assistant" message={t.chat.welcome} />

        {/* Suggested Questions (before first user message) */}
        {chatMessages.length === 0 ? (
          <View style={styles.suggestionsBlock}>
            <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
              {t.chat.tryAsking}
            </Text>
            <View style={styles.suggestionsList}>
              {SUGGESTED_CHAT_QUESTIONS.map((q) => (
                <ListRow
                  key={q}
                  leftIcon="spark"
                  title={q}
                  disabled={sending}
                  onPress={() => handleSend(q)}
                />
              ))}
            </View>

            {pastConversations.length > 0 ? (
              <ListRow
                leftIcon="chat"
                title="Previous conversations"
                subtitle={`${pastConversations.length} saved ${
                  pastConversations.length === 1 ? 'chat' : 'chats'
                }`}
                onPress={() => setHistoryOpen(true)}
              />
            ) : null}
          </View>
        ) : (
          <View style={styles.messagesStack}>
            {chatMessages.map((msg) => {
              const rec = msg.recommendedRecipe;
              const recAllergyConflicts = rec
                ? checkRecommendationAllergies(rec, preferences.allergies)
                : [];
              const onlineImageUrl = rec
                ? rec.imageMeta?.imageUrl || rec.recipe?.imageUri || null
                : null;
              const isOnlineImageLoading = Boolean(loadingImageIds[msg.id]);
              const showOnlineImage = Boolean(onlineImageUrl) && !failedThumbIds[msg.id];
              const recAttribution = rec?.imageMeta || rec?.recipe?.imageAttribution || null;

              return (
                <View key={msg.id} style={styles.messageGroup}>
                  <ChatMessageBubble
                    speaker={msg.sender}
                    message={msg.message}
                    error={Boolean(msg.error)}
                    errorKind={msg.errorKind}
                    retryLabel={t.common.retry}
                    onRetry={
                      msg.error && msg.retryPrompt
                        ? () => handleRetryFailed(msg)
                        : undefined
                    }
                  />

                  {/* Interactive Recipe Recommendation Card (Figma node 2:73) */}
                  {rec ? (
                    <View style={styles.recGroup}>
                      <View
                        style={[
                          styles.recCard,
                          { backgroundColor: colors.card, borderColor: colors.line },
                        ]}
                      >
                        {isOnlineImageLoading ? (
                          <RecipeImagePlaceholder loading height={132} />
                        ) : showOnlineImage && onlineImageUrl ? (
                          <Image
                            source={{ uri: onlineImageUrl }}
                            style={styles.recImage}
                            resizeMode="cover"
                            onError={() =>
                              setFailedThumbIds((prev) => ({ ...prev, [msg.id]: true }))
                            }
                          />
                        ) : (
                          <RecipeImagePlaceholder height={132} />
                        )}
                        <View style={styles.recBody}>
                          {showOnlineImage && recAttribution ? (
                            <ImageAttributionNote attribution={recAttribution} />
                          ) : null}
                          {rec.category || rec.difficulty ? (
                            <Text style={[Typography.eyebrow, { color: colors.accent }]}>
                              {[rec.category, rec.difficulty]
                                .filter(Boolean)
                                .join('  /  ')
                                .toUpperCase()}
                            </Text>
                          ) : null}
                          <Text style={[Typography.cardTitle, { color: colors.ink }]}>
                            {rec.dishName}
                          </Text>
                          <Text style={[Typography.meta, { color: colors.sub }]}>
                            {[
                              rec.prepTime ? `${rec.prepTime} min prep` : null,
                              rec.cookTime ? `${rec.cookTime} min cook` : null,
                              rec.servings ? `${rec.servings} servings` : null,
                              typeof rec.estimatedCostPHP === 'number'
                                ? `${formatPHP(rec.estimatedCostPHP)} est.`
                                : null,
                            ]
                              .filter(Boolean)
                              .join(' · ')}
                          </Text>
                          <Text style={[Typography.hint, { color: colors.sub }]}>
                            {rec.description}
                          </Text>

                          {rec.ingredientPreview && rec.ingredientPreview.length > 0 ? (
                            <View style={styles.previewChips}>
                              {rec.ingredientPreview.slice(0, 5).map((ing) => (
                                <FilterChip key={ing} label={ing} />
                              ))}
                            </View>
                          ) : null}

                          {recAllergyConflicts.length > 0 ? (
                            <CalloutCard
                              icon="alert"
                              title={`Allergy check: ${recAllergyConflicts.join(', ')}`}
                              description="This dish may conflict with your saved allergies. AI allergen info may be incomplete — verify labels or ask for substitutions."
                            />
                          ) : null}

                          <AppButton
                            label="View Full Recipe"
                            loading={openingRecipeDish === rec.dishName}
                            disabled={Boolean(openingRecipeDish)}
                            onPress={() => handleOpenRecommendedRecipe(msg, rec)}
                          />
                        </View>
                      </View>

                      <ListRow
                        leftIcon="chat"
                        title="More cooking tips"
                        subtitle={`Ask for beginner tips for ${rec.dishName}`}
                        disabled={sending}
                        onPress={() =>
                          handleSend(`Give me practical beginner cooking tips for ${rec.dishName}.`)
                        }
                      />
                    </View>
                  ) : null}

                  {/* Interactive Video Recommendation Card (Figma node 2:75 — zero fake metadata) */}
                  {msg.videoSuggestion ? (
                    <VideoRecommendationCard
                      eyebrow="YOUTUBE · VIDEO GUIDE"
                      title={`${msg.videoSuggestion.dishName} tutorial`}
                      subtitle="Opens YouTube cooking tutorials. Channel and duration appear only when live YouTube results are loaded."
                      thumbnail={LocalImages.ytPreview}
                      actionLabel="Watch on YouTube"
                      onPress={() =>
                        router.push({
                          pathname: '/videos',
                          params: {
                            dish: msg.videoSuggestion!.dishName,
                            q: msg.videoSuggestion!.query,
                          },
                        })
                      }
                    />
                  ) : null}
                </View>
              );
            })}

            {sending ? <AssistantTypingBubble state={loadingMode} /> : null}
          </View>
        )}
      </ScrollView>

      {/* Bottom Multiline Message Composer */}
      <View style={[styles.composerBar, { backgroundColor: colors.bg }]}>
        <AppInput
          variant="search"
          leadingIcon="search"
          value={draft}
          onChangeText={setDraft}
          onClear={() => setDraft('')}
          placeholder={t.chat.inputPlaceholder}
          multiline
          compactMultiline
          blurOnSubmit={false}
          returnKeyType="send"
          onSubmitEditing={() => handleSend()}
          containerStyle={styles.composerInput}
          showClear={false}
          disabled={sending}
        />
        <Pressable
          onPress={() => handleSend()}
          disabled={sending || !draft.trim()}
          accessibilityRole="button"
          accessibilityLabel="Send message"
          accessibilityState={{ disabled: sending || !draft.trim() }}
          style={({ pressed }) => [
            styles.sendBtn,
            {
              opacity: sending || !draft.trim() ? 0.4 : pressed ? 0.75 : 1,
            },
          ]}
        >
          <Icon name="next" size={24} color={colors.orange} />
        </Pressable>
      </View>

      {/* New Conversation Dialog (preserves previous conversations in SQLite) */}
      <AppDialog
        visible={menuOpen}
        icon="chat"
        title="Start a new conversation?"
        description="Your current conversation stays saved in history while you open a fresh chat."
        primaryLabel={t.chat.newChat}
        onPrimary={async () => {
          setMenuOpen(false);
          triggerHaptic('light');
          await startNewConversation();
        }}
        secondaryLabel={pastConversations.length > 0 ? 'View Past Chats' : t.common.cancel}
        onSecondary={() => {
          setMenuOpen(false);
          if (pastConversations.length > 0) {
            setHistoryOpen(true);
          }
        }}
      />

      {/* Saved Conversations Switcher Dialog */}
      <AppDialog
        visible={historyOpen}
        icon="chat"
        title="Saved conversations"
        description="Reopen an earlier conversation from local history."
        primaryLabel="Close"
        onPrimary={() => setHistoryOpen(false)}
      >
        <View style={styles.historyList}>
          {pastConversations.slice(0, 5).map((conv) => (
            <ListRow
              key={conv.id}
              leftIcon="chat"
              title={conv.title}
              subtitle={`${conv.messageCount} ${
                conv.messageCount === 1 ? 'message' : 'messages'
              } · ${formatRelativeDate(conv.updatedAt)}`}
              onPress={async () => {
                setHistoryOpen(false);
                triggerHaptic('light');
                await selectConversation(conv.id);
              }}
            />
          ))}
        </View>
      </AppDialog>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  root: {
    flex: 1,
  },
  flex: {
    flex: 1,
  },
  scrollContent: {
    paddingHorizontal: Spacing.screenHorizontal,
    paddingTop: Spacing.md,
    paddingBottom: 24,
    gap: Spacing.sectionGap,
  },
  identityRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 14,
  },
  sparkBadge: {
    width: 56,
    height: 56,
    borderRadius: Radius.bubble,
    alignItems: 'center',
    justifyContent: 'center',
  },
  identityCopy: {
    flex: 1,
    gap: 2,
  },
  contextWrap: {
    flexDirection: 'row',
    flexWrap: 'wrap',
  },
  suggestionsBlock: {
    gap: Spacing.md,
  },
  suggestionsList: {
    gap: Spacing.componentGap,
  },
  messagesStack: {
    gap: Spacing.md,
  },
  messageGroup: {
    gap: Spacing.componentGap,
  },
  recGroup: {
    gap: Spacing.sm,
  },
  recCard: {
    borderWidth: 1,
    borderRadius: Radius.card,
    overflow: 'hidden',
  },
  recImage: {
    width: '100%',
    height: 140,
  },
  recBody: {
    padding: Spacing.cardPadding,
    gap: Spacing.sm,
  },
  previewChips: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.xs,
  },
  composerBar: {
    flexDirection: 'row',
    alignItems: 'flex-end',
    gap: Spacing.componentGap,
    paddingHorizontal: Spacing.screenHorizontal,
    paddingTop: Spacing.sm,
    paddingBottom: Spacing.sm,
  },
  composerInput: {
    flex: 1,
  },
  sendBtn: {
    width: 44,
    height: 44,
    alignItems: 'center',
    justifyContent: 'center',
  },
  historyList: {
    width: '100%',
    gap: Spacing.sm,
  },
});
