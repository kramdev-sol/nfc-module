import { registerWebModule, NativeModule } from 'expo';

import { NfcModuleEvents } from './NfcModule.types';

class NfcModule extends NativeModule<NfcModuleEvents> {
  PI = Math.PI;
  async setValueAsync(value: string): Promise<void> {
    this.emit('onChange', { value });
  }
  hello() {
    return 'Hello world! 👋';
  }
}

export default registerWebModule(NfcModule, 'NfcModule');
