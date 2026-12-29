import React from 'react';
import {
  Platform,
  StyleSheet,
  View,
  ViewStyle,
  StyleProp,
} from 'react-native';
import { BlurView } from 'expo-blur';
import { LinearGradient } from 'expo-linear-gradient';
import { GlassView, isLiquidGlassAvailable } from 'expo-glass-effect';

interface LiquidGlassProps {
  children: React.ReactNode;
  style?: StyleProp<ViewStyle>;
  contentStyle?: StyleProp<ViewStyle>;
  borderRadius?: number;
  intensity?: number;
  tint?: 'light' | 'dark' | 'default';
  interactive?: boolean;
}

const useNativeGlass = Platform.OS === 'ios' && isLiquidGlassAvailable();

export function LiquidGlass({
  children,
  style,
  contentStyle,
  borderRadius = 24,
  intensity = 45,
  tint = 'dark',
  interactive = false,
}: LiquidGlassProps) {
  if (useNativeGlass) {
    return (
      <GlassView
        glassEffectStyle="regular"
        isInteractive={interactive}
        style={[
          styles.base,
          { borderRadius },
          styles.iosShadow,
          style,
        ]}
      >
        <View style={[styles.content, contentStyle]}>{children}</View>
      </GlassView>
    );
  }

  const isDark = tint === 'dark';

  return (
    <View
      style={[
        styles.base,
        { borderRadius },
        styles.androidShadow,
        style,
      ]}
    >
      {/* 1. Real-time blur background */}
      <BlurView
        intensity={intensity}
        tint={isDark ? 'dark' : 'light'}
        experimentalBlurMethod="dimezisBlurView"
        style={StyleSheet.absoluteFill}
      />

      {/* 2. Base translucent tint (meniru kaca bening, bukan abu-abu kusam) */}
      <View
        style={[
          StyleSheet.absoluteFill,
          {
            backgroundColor: isDark
              ? 'rgba(18, 22, 28, 0.28)'
              : 'rgba(255, 255, 255, 0.18)',
          },
        ]}
      />

      {/* 3. Specular light sheen diagonal (efek pantulan cahaya di permukaan kaca) */}
      <LinearGradient
        colors={
          isDark
            ? [
                'rgba(255, 255, 255, 0.22)',
                'rgba(255, 255, 255, 0.06)',
                'rgba(255, 255, 255, 0.01)',
                'rgba(255, 255, 255, 0.08)',
              ]
            : [
                'rgba(255, 255, 255, 0.55)',
                'rgba(255, 255, 255, 0.18)',
                'rgba(255, 255, 255, 0.05)',
                'rgba(255, 255, 255, 0.22)',
              ]
        }
        locations={[0, 0.35, 0.7, 1]}
        start={{ x: 0, y: 0 }}
        end={{ x: 1, y: 1 }}
        style={StyleSheet.absoluteFill}
        pointerEvents="none"
      />

      {/* 4. Top-edge inner highlight (rim light tipis khas iOS) */}
      <View
        pointerEvents="none"
        style={[
          styles.innerRim,
          {
            borderRadius,
            borderTopColor: isDark
              ? 'rgba(255, 255, 255, 0.42)'
              : 'rgba(255, 255, 255, 0.75)',
            borderLeftColor: isDark
              ? 'rgba(255, 255, 255, 0.22)'
              : 'rgba(255, 255, 255, 0.45)',
            borderRightColor: isDark
              ? 'rgba(255, 255, 255, 0.12)'
              : 'rgba(255, 255, 255, 0.28)',
            borderBottomColor: isDark
              ? 'rgba(255, 255, 255, 0.08)'
              : 'rgba(255, 255, 255, 0.2)',
          },
        ]}
      />

      <View style={[styles.content, contentStyle]}>{children}</View>
    </View>
  );
}

const styles = StyleSheet.create({
  base: {
    overflow: 'hidden',
  },
  content: {
    zIndex: 2,
  },
  innerRim: {
    position: 'absolute',
    top: 0,
    right: 0,
    bottom: 0,
    left: 0,
    borderWidth: 1,
    zIndex: 1,
  },
  iosShadow: {
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 10 },
    shadowOpacity: 0.22,
    shadowRadius: 20,
  },
  androidShadow: {
    elevation: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 8 },
    shadowOpacity: 0.28,
    shadowRadius: 16,
  },
});