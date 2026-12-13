import React, { useCallback, useEffect, useRef, useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { matchLocalImageKey, resolveRecipeImage } from '@/constants/assets';
import { Spacing } from '@/constants/spacing';
import { ApiError } from '@/services/api';
import {
  buildYouTubeSearchUrl,
  fetchCookingVideos,
  getCachedCookingVideos,
  openExternalYouTubeUrl,
  openYouTubeVideo,
} from '@/services/youtubeService';
import { YouTubeVideoItem } from '@/types';
import { formatRelativeDate } from '@/utils/formatting';
import {
  AppButton,
  AppInput,
  CalloutCard,
  ListRow,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
  VideoRecommendationCard,
} from '@/components';

type VideoViewState = 'loading' | 'success' | 'empty' | 'config' | 'quota' | 'offline' | 'error';

/**
 * Exact Figma Section 08 YouTube Recommendations & Cooking Videos screens
 * (nodes 2:84 Recommendation, 2:86 Cooking Videos, 2:88 Video Empty, 2:90 Video Loading, 2:92 Video Error).
 * All video cards render strictly real YouTube Data API v3 metadata; when server YouTube
 * credentials are unconfigured, displays a clear configuration state + safe external search handoff.
 */
export default function VideosScreen() {
  const { activeRecipe, t, triggerHaptic } = useApp();
  const { preferences } = useProfile();
  const router = useRouter();
  const { dish, q } = useLocalSearchParams<{ dish?: string; q?: string }>();

  const initialDish = (dish || activeRecipe?.dishName || 'Chicken Adobo').trim();
  const initialQuery = (q || initialDish).trim();

  const [searchInput, setSearchInput] = useState(initialDish);
  const [activeQuery, setActiveQuery] = useState(initialQuery);
  const [viewState, setViewState] = useState<VideoViewState>('loading');
  const [videos, setVideos] = useState<YouTubeVideoItem[]>([]);
  const [showingOfflineCache, setShowingOfflineCache] = useState(false);
  const [searchUrl, setSearchUrl] = useState(() => buildYouTubeSearchUrl(initialQuery));
  const [launchError, setLaunchError] = useState<string | null>(null);

  const requestSeqRef = useRef(0);
  const inFlightRef = useRef(false);

  const runSearch = useCallback(
    async (queryToRun: string, dishLabel?: string) => {
      const cleaned = queryToRun.replace(/\s+/g, ' ').trim();
      if (!cleaned) return;
      if (inFlightRef.current) return;

      const seq = ++requestSeqRef.current;
      inFlightRef.current = true;
      setActiveQuery(cleaned);
      setSearchUrl(buildYouTubeSearchUrl(cleaned));
      setLaunchError(null);
      setShowingOfflineCache(false);
      setViewState('loading');

      try {
        const data = await fetchCookingVideos({
          query: cleaned,
          dish: dishLabel,
          maxResults: 6,
          language: preferences.language,
        });

        if (seq !== requestSeqRef.current) return;

        setSearchUrl(data.searchUrl || buildYouTubeSearchUrl(cleaned));
        if (!data.apiConfigured) {
          setVideos([]);
          setViewState('config');
        } else if (data.videos.length === 0) {
          setVideos([]);
          setViewState('empty');
        } else {
          setVideos(data.videos);
          setViewState('success');
        }
      } catch (err) {
        if (seq !== requestSeqRef.current) return;

        if (err instanceof ApiError && err.code === 'YOUTUBE_NOT_CONFIGURED') {
          setVideos([]);
          setViewState('config');
        } else if (
          err instanceof ApiError &&
          (err.code === 'YOUTUBE_QUOTA_EXCEEDED' || err.code === 'RATE_LIMITED')
        ) {
          setVideos([]);
          setViewState('quota');
        } else if (
          err instanceof ApiError &&
          (err.code === 'NETWORK_UNAVAILABLE' || err.code === 'BACKEND_UNAVAILABLE')
        ) {
          const cached = getCachedCookingVideos(cleaned, preferences.language);
          if (cached && cached.videos.length > 0) {
            setVideos(cached.videos);
            setShowingOfflineCache(true);
            setViewState('success');
          } else {
            setVideos([]);
            setViewState('offline');
          }
        } else {
          setVideos([]);
          setViewState('error');
        }
      } finally {
        if (seq === requestSeqRef.current) {
          inFlightRef.current = false;
        }
      }
    },
    [preferences.language]
  );

  useEffect(() => {
    setSearchInput(initialDish);
    runSearch(initialQuery, initialDish);
    return () => {
      requestSeqRef.current += 1;
      inFlightRef.current = false;
    };
  }, [initialQuery, initialDish, runSearch]);

  const handleSubmitSearch = () => {
    const trimmed = searchInput.trim();
    if (!trimmed || inFlightRef.current) return;
    triggerHaptic('light');
    runSearch(trimmed, trimmed);
  };

  const handleCancelSearch = () => {
    requestSeqRef.current += 1;
    inFlightRef.current = false;
    triggerHaptic('light');
    if (videos.length > 0) {
      setViewState('success');
    } else {
      setViewState('empty');
    }
  };

  const handleOpenInAppPlayer = (video: YouTubeVideoItem) => {
    setLaunchError(null);
    triggerHaptic('light');
    router.push({
      pathname: '/videos/player',
      params: {
        videoId: video.videoId,
        title: video.title,
        channelName: video.channelName,
        ...(video.duration ? { duration: video.duration } : {}),
        ...(video.publishedAt ? { publishedAt: video.publishedAt } : {}),
        ...(video.description ? { description: video.description } : {}),
        ...(typeof video.embeddable === 'boolean'
          ? { embeddable: video.embeddable ? '1' : '0' }
          : {}),
        ...(video.ageRestricted ? { ageRestricted: '1' } : {}),
      },
    });
  };

  const handleOpenVideoExternal = async (video: YouTubeVideoItem) => {
    setLaunchError(null);
    triggerHaptic('light');
    const res = await openYouTubeVideo(video.videoId);
    if (!res.ok) {
      setLaunchError(res.error || t.videos.launchErrorTitle);
      triggerHaptic('error');
    }
  };

  const handleOpenExternalSearch = async () => {
    setLaunchError(null);
    triggerHaptic('light');
    const res = await openExternalYouTubeUrl(searchUrl);
    if (!res.ok) {
      setLaunchError(res.error || t.videos.launchErrorTitle);
      triggerHaptic('error');
    }
  };

  const displayDishTitle = searchInput.trim() || activeQuery;

  const bottomControls =
    viewState === 'loading' ? (
      <>
        <AppButton label={t.videos.cancelSearch} variant="quiet" onPress={handleCancelSearch} />
        <AppButton
          label={t.videos.viewRecipeInstructions}
          variant="quiet"
          onPress={() => router.back()}
        />
      </>
    ) : viewState === 'empty' ? (
      <>
        <AppButton label={t.videos.searchYouTube} icon="play" onPress={handleOpenExternalSearch} />
        <AppButton
          label={t.videos.viewRecipeInstructions}
          variant="quiet"
          onPress={() => router.back()}
        />
      </>
    ) : viewState === 'error' || viewState === 'offline' || viewState === 'quota' ? (
      <>
        <AppButton
          label={t.videos.retry}
          onPress={() => {
            triggerHaptic('light');
            runSearch(activeQuery, displayDishTitle);
          }}
        />
        <AppButton
          label={t.videos.searchYouTube}
          variant="quiet"
          icon="play"
          onPress={handleOpenExternalSearch}
        />
        <AppButton
          label={t.videos.viewRecipeInstructions}
          variant="quiet"
          onPress={() => router.back()}
        />
      </>
    ) : (
      <AppButton
        label={t.videos.viewRecipeInstructions}
        variant="quiet"
        onPress={() => router.back()}
      />
    );

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title={t.videos.header} />}
      bottomControls={bottomControls}
    >
      <ScreenIntro
        eyebrow={
          viewState === 'success'
            ? t.videos.eyebrow
            : displayDishTitle.toUpperCase()
        }
        title={`${displayDishTitle} ${t.videos.titleSuffix}`}
        subtitle={`${t.videos.subtitlePrefix} ${displayDishTitle}.`}
      />

      {/* Explicit-submit search input (never fires per keystroke) */}
      <View style={styles.searchRow}>
        <AppInput
          variant="search"
          value={searchInput}
          onChangeText={setSearchInput}
          onClear={() => setSearchInput('')}
          placeholder={t.videos.searchPlaceholder}
          returnKeyType="search"
          onSubmitEditing={handleSubmitSearch}
          disabled={viewState === 'loading'}
          containerStyle={styles.searchInput}
        />
        <AppButton
          label={t.videos.searchButton}
          variant="quiet"
          fullWidth={false}
          disabled={viewState === 'loading' || !searchInput.trim()}
          onPress={handleSubmitSearch}
          style={styles.searchBtn}
        />
      </View>

      {launchError ? (
        <CalloutCard
          icon="alert"
          title={t.videos.launchErrorTitle}
          description={launchError}
        />
      ) : null}

      {showingOfflineCache ? (
        <CalloutCard
          icon="alert"
          title={t.videos.cachedBannerTitle}
          description={t.videos.cachedBannerSub}
        />
      ) : null}

      {/* Loading State (Figma 2:90) */}
      {viewState === 'loading' ? (
        <StateCard
          icon="play"
          loading
          eyebrow={t.videos.loadingEyebrow}
          title={t.videos.loadingTitle}
          description={`${t.videos.loadingSubPrefix} ${activeQuery}.`}
        />
      ) : null}

      {/* Success State — Real YouTube Data API v3 results (Figma 2:86) */}
      {viewState === 'success' ? (
        <View style={styles.videoList}>
          {videos.map((video) => {
            const publishedLabel = video.publishedAt
              ? formatRelativeDate(video.publishedAt)
              : undefined;
            const metaLine = [video.channelName, publishedLabel].filter(Boolean).join(' · ');
            return (
              <VideoRecommendationCard
                key={video.videoId}
                eyebrow={`YOUTUBE · ${video.channelName.toUpperCase()}`}
                title={video.title}
                metaText={metaLine}
                subtitle={video.description}
                thumbnail={video.thumbnailUrl ? { uri: video.thumbnailUrl } : undefined}
                duration={video.duration}
                actionLabel={t.videos.watchOnYouTube}
                onPress={() => handleOpenInAppPlayer(video)}
                onActionPress={() => handleOpenVideoExternal(video)}
              />
            );
          })}

          <ListRow
            leftIcon="search"
            title={t.videos.findMore}
            subtitle={`${t.videos.findMoreSubPrefix} "${displayDishTitle}"`}
            onPress={handleOpenExternalSearch}
          />
        </View>
      ) : null}

      {/* Empty State (Figma 2:88) */}
      {viewState === 'empty' ? (
        <StateCard
          icon="play"
          eyebrow={t.videos.emptyEyebrow}
          title={t.videos.emptyTitle}
          description={t.videos.emptySub}
        />
      ) : null}

      {/* Configuration Missing Fallback State (Section 10 — zero fabricated results) */}
      {viewState === 'config' ? (
        <View style={styles.videoList}>
          <StateCard
            icon="alert"
            eyebrow={t.videos.configEyebrow}
            title={t.videos.configTitle}
            description={t.videos.configSub}
          />

          <VideoRecommendationCard
            eyebrow={t.videos.externalFallbackEyebrow}
            title={`${t.videos.externalFallbackTitle}: ${displayDishTitle}`}
            subtitle={t.videos.externalFallbackSub}
            thumbnail={resolveRecipeImage(
              activeRecipe?.imageUri,
              matchLocalImageKey(displayDishTitle)
            )}
            actionLabel={t.videos.searchYouTube}
            onPress={handleOpenExternalSearch}
          />

          <ListRow
            leftIcon="rotate"
            title={t.videos.retry}
            subtitle={t.videos.loadingTitle}
            onPress={() => {
              triggerHaptic('light');
              runSearch(activeQuery, displayDishTitle);
            }}
          />
        </View>
      ) : null}

      {/* Offline State (Section 9E) */}
      {viewState === 'offline' ? (
        <StateCard
          icon="alert"
          eyebrow={t.videos.offlineEyebrow}
          title={t.videos.offlineTitle}
          description={t.videos.offlineSub}
        />
      ) : null}

      {/* Quota Exceeded State */}
      {viewState === 'quota' ? (
        <StateCard
          icon="alert"
          eyebrow={t.videos.quotaEyebrow}
          title={t.videos.quotaTitle}
          description={t.videos.quotaSub}
        />
      ) : null}

      {/* Error State (Figma 2:92) */}
      {viewState === 'error' ? (
        <StateCard
          icon="alert"
          eyebrow={t.videos.errorEyebrow}
          title={t.videos.errorTitle}
          description={t.videos.errorSub}
        />
      ) : null}
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  searchRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.sm,
    width: '100%',
  },
  searchInput: {
    flex: 1,
  },
  searchBtn: {
    minHeight: 48,
    paddingHorizontal: Spacing.base,
  },
  videoList: {
    gap: Spacing.sectionGap,
  },
});
