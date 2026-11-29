const config = {
  preset: 'react-native-harness',
  // react-native-vision-camera-skia and react-native-vision-camera-barcode-scanner
  // are not on Nitro V1 yet, so this app does not install them. They are excluded
  // in testMatch rather than testPathIgnorePatterns because the harness CLI passes
  // its own --testPathIgnorePatterns, which replaces the config's list.
  testMatch: [
    '<rootDir>/__tests__/**/*.harness.{js,jsx,ts,tsx}',
    '!**/__tests__/visioncamera.skia-camera.harness.tsx',
    '!**/__tests__/visioncamera.barcode-scanner.harness.ts',
  ],
}

export default config
