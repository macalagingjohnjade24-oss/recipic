import React, { useEffect, useMemo, useRef, useState } from 'react';
import { ActivityIndicator, Pressable, StyleSheet, View } from 'react-native';
import { useLocalSearchParams } from 'expo-router';
import { WebView, WebViewMessageEvent } from 'react-native-webview';
import type { ShouldStartLoadRequest } from 'react-native-webview/lib/WebViewTypes';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { Radius, Spacing } from '@/constants/spacing';
import {
  buildYouTubeEmbedHtml,
  classifyYouTubeEmbedError,
  isAllowedEmbedNavigationUrl,
  isValidYouTubeVideoId,
  openYouTubeVideo,
  YOUTUBE_EMBED_ORIGIN,
  YouTubeEmbedErrorKind,
} from '@/services/youtubeService';
import { formatRelativeDate } from '@/utils/formatting';
import {
  AppButton,
  AppText,
  CalloutCard,
  Icon,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

const PLAYER_LOAD_TIMEOUT_MS = 18_000;

/**
 * In-app YouTube embedded video player screen.
 * Loads the official YouTube embed (https://www.youtube.com/embed/VIDEO_ID) with autoplay
 * disabled, native playback controls preserved, full error detection (100/101/150/153/network/invalid ID),
 * real video metadata, and a single visible "Watch on YouTube" button for external playback.
 */
export default function VideoPlayerScreen() {
  const { colors, isDark } = useTheme();
  const { t, triggerHaptic } = useApp();
  const params = useLocalSearchParams<{
    videoId?: string;
    title?: string;
    channelName?: string;
    duration?: string;
    publishedAt?: string;
    description?: string;
    embeddable?: string;
    ageRestricted?: string;
  }>();

  const cleanVideoId = (params.videoId || '').trim();
  const title = (params.title || '').trim();
  const channelName = (params.channelName || '').trim();
  const duration = (params.duration || '').trim();
  const publishedAt = (params.publishedAt || '').trim();
  const description = (params.description || '').trim();
  const isEmbeddableFlag = params.embeddable !== '0';
  const isAgeRestrictedFlag = params.ageRestricted === '1';

  const validId = isValidYouTubeVideoId(cleanVideoId);

  const initialError: YouTubeEmbedErrorKind | null = !validId
    ? 'invalid_id'
    : !isEmbeddableFlag
      ? 'embed_disabled'
      : isAgeRestrictedFlag
        ? 'age_restricted'
        : null;

  const [playerError, setPlayerError] = useState<YouTubeEmbedErrorKind | null>(initialError);
  const [isLoading, setIsLoading] = useState<boolean>(!initialError);
  const [reloadNonce, setReloadNonce] = useState(0);
  const [launchError, setLaunchError] = useState<string | null>(null);
  const loadedRef = useRef(false);

  // Sync error state if route params change
  useEffect(() => {
    loadedRef.current = false;
    setPlayerError(initialError);
    setIsLoading(!initialError);
    setLaunchError(null);
  }, [cleanVideoId, initialError]);

  // Guard against stalled network loads inside WebView
  useEffect(() => {
    if (playerError || !validId) return;
    loadedRef.current = false;
    setIsLoading(true);
    const timer = setTimeout(() => {
      if (!loadedRef.current) {
        setIsLoading(false);
        setPlayerError('network');
      }
    }, PLAYER_LOAD_TIMEOUT_MS);
    return () => clearTimeout(timer);
  }, [cleanVideoId, playerError, reloadNonce, validId]);

  const playerBackdrop = isDark ? colors.bg : colors.ink;

  const embedHtml = useMemo(() => {
    if (!validId) return '';
    return buildYouTubeEmbedHtml(cleanVideoId, playerBackdrop);
  }, [cleanVideoId, playerBackdrop, validId]);

  const handleWebViewLoadEnd = () => {
    loadedRef.current = true;
    setIsLoading(false);
  };

  const handleWebViewMessage = (event: WebViewMessageEvent) => {
    try {
      const payload = JSON.parse(event.nativeEvent.data) as { type?: string; code?: number };
      if (payload.type === 'yt_ready') {
        loadedRef.current = true;
        setIsLoading(false);
      } else if (payload.type === 'yt_error') {
        loadedRef.current = true;
        setIsLoading(false);
        setPlayerError(classifyYouTubeEmbedError(Number(payload.code) || 0));
      }
    } catch {
      // Ignore malformed messages from third-party iframe scripts
    }
  };

  const handleShouldStartLoad = (request: ShouldStartLoadRequest): boolean => {
    // Only restrict top-frame escapes so YouTube embed subframes load reliably on Android
    if (request.isTopFrame === false) {
      return true;
    }
    return isAllowedEmbedNavigationUrl(request.url);
  };

  const handleRetryLoad = () => {
    if (!validId || !isEmbeddableFlag || isAgeRestrictedFlag) return;
    triggerHaptic('light');
    loadedRef.current = false;
    setPlayerError(null);
    setIsLoading(true);
    setReloadNonce((n) => n + 1);
  };

  const handleWatchOnYouTube = async () => {
    setLaunchError(null);
    triggerHaptic('light');
    const res = await openYouTubeVideo(cleanVideoId);
    if (!res.ok) {
      setLaunchError(res.error || t.videos.launchErrorTitle);
      triggerHaptic('error');
    }
  };

  const errorDescription = useMemo(() => {
    switch (playerError) {
      case 'invalid_id':
        return t.videos.playerInvalidId;
      case 'embed_disabled':
        return t.videos.playerEmbedDisabled;
      case 'unavailable':
        return t.videos.playerPrivateOrDeleted;
      case 'age_restricted':
        return t.videos.playerAgeRestricted;
      case 'network':
        return t.videos.playerNetworkError;
      case 'playback_error':
        return t.videos.playerPlaybackError;
      default:
        return '';
    }
  }, [playerError, t.videos]);

  const publishedLabel = publishedAt ? formatRelativeDate(publishedAt) : '';
  const metaLine = [channelName, duration, publishedLabel].filter(Boolean).join(' · ');
  const canRetryEmbed =
    validId &&
    isEmbeddableFlag &&
    !isAgeRestrictedFlag &&
    (playerError === 'network' || playerError === 'playback_error');

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title={t.videos.playerHeader} />}
      bottomControls={
        <AppButton
          label={t.videos.watchOnYouTube}
          icon="play"
          disabled={!validId}
          onPress={handleWatchOnYouTube}
        />
      }
    >
      {/* 16:9 Official YouTube Embedded Player or Clean Unavailable State */}
      {playerError ? (
        <StateCard
          icon="alert"
          eyebrow={t.videos.playerUnavailableEyebrow}
          title={t.videos.playerUnavailableTitle}
          description={errorDescription}
        >
          {canRetryEmbed ? (
            <Pressable
              onPress={handleRetryLoad}
              accessibilityRole="button"
              accessibilityLabel={t.videos.retry}
              style={({ pressed }) => [
                styles.retryLink,
                { borderColor: colors.line, backgroundColor: colors.card, opacity: pressed ? 0.8 : 1 },
              ]}
            >
              <Icon name="rotate" size={14} color={colors.accent} />
              <AppText variant="meta" color="accent">
                {t.videos.retry}
              </AppText>
            </Pressable>
          ) : null}
        </StateCard>
      ) : (
        <View
          style={[
            styles.playerFrame,
            {
              backgroundColor: playerBackdrop,
              borderColor: colors.line,
            },
          ]}
        >
          <WebView
            key={`${cleanVideoId}-${reloadNonce}`}
            source={{
              html: embedHtml,
              baseUrl: YOUTUBE_EMBED_ORIGIN,
            }}
            originWhitelist={['https://*', 'about:blank']}
            style={[styles.webview, { backgroundColor: playerBackdrop }]}
            javaScriptEnabled
            domStorageEnabled
            allowsFullscreenVideo
            allowsInlineMediaPlayback
            mediaPlaybackRequiresUserAction={false}
            thirdPartyCookiesEnabled
            setSupportMultipleWindows={false}
            mixedContentMode="never"
            onLoadEnd={handleWebViewLoadEnd}
            onMessage={handleWebViewMessage}
            onShouldStartLoadWithRequest={handleShouldStartLoad}
            onError={() => {
              loadedRef.current = true;
              setIsLoading(false);
              setPlayerError('network');
            }}
            onHttpError={(syntheticEvent) => {
              if (syntheticEvent.nativeEvent.statusCode >= 400) {
                loadedRef.current = true;
                setIsLoading(false);
                setPlayerError('network');
              }
            }}
            onRenderProcessGone={() => {
              loadedRef.current = true;
              setIsLoading(false);
              setPlayerError('playback_error');
            }}
          />
          {isLoading ? (
            <View
              pointerEvents="none"
              style={[styles.loadingOverlay, { backgroundColor: colors.surface }]}
            >
              <ActivityIndicator size="small" color={colors.orange} />
              <AppText variant="meta" color="sub">
                {t.videos.playerLoading}
              </AppText>
            </View>
          ) : null}
        </View>
      )}

      {launchError ? (
        <CalloutCard
          icon="alert"
          title={t.videos.launchErrorTitle}
          description={launchError}
        />
      ) : null}

      {/* Real Video Title, Channel & Description Metadata */}
      {title || channelName || description ? (
        <View
          style={[
            styles.metaCard,
            { backgroundColor: colors.card, borderColor: colors.line },
          ]}
        >
          <AppText variant="eyebrow" color="accent" numberOfLines={1}>
            {channelName ? `YOUTUBE · ${channelName.toUpperCase()}` : 'YOUTUBE'}
          </AppText>
          {title ? (
            <AppText variant="sectionTitle" color="ink">
              {title}
            </AppText>
          ) : null}
          {metaLine ? (
            <AppText variant="meta" color="sub">
              {metaLine}
            </AppText>
          ) : null}
          {description ? (
            <AppText variant="body" color="sub" style={styles.description}>
              {description}
            </AppText>
          ) : null}
        </View>
      ) : null}
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  playerFrame: {
    width: '100%',
    aspectRatio: 16 / 9,
    borderRadius: Radius.card,
    borderWidth: 1,
    overflow: 'hidden',
    position: 'relative',
  },
  webview: {
    flex: 1,
  },
  loadingOverlay: {
    position: 'absolute',
    top: 0,
    right: 0,
    bottom: 0,
    left: 0,
    alignItems: 'center',
    justifyContent: 'center',
    gap: Spacing.sm,
  },
  retryLink: {
    alignSelf: 'flex-start',
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    paddingHorizontal: Spacing.md,
    paddingVertical: 8,
    borderRadius: Radius.chip,
    borderWidth: 1,
  },
  metaCard: {
    width: '100%',
    borderRadius: Radius.card,
    borderWidth: 1,
    padding: Spacing.cardPadding,
    gap: Spacing.sm,
  },
  description: {
    marginTop: Spacing.xs,
  },
});
