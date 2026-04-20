import { NativeModule, requireNativeModule } from 'expo';

import { NfcModuleEvents } from './NfcModule.types';

declare class NfcModule extends NativeModule<NfcModuleEvents> {
  PI: number;
  hello(): string;
  setValueAsync(value: string): Promise<void>;
}

// This call loads the native module object from the JSI.
export default requireNativeModule<NfcModule>('NfcModule');
