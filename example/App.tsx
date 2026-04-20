// example/App.tsx

import { StyleSheet, Text, View, TouchableOpacity, Alert } from 'react-native';
import { useEffect, useState } from 'react';
import * as NfcModule from 'nfc-module';

export default function App() {
  const [isSharing, setIsSharing] = useState(false);
  const [readCount, setReadCount] = useState(0);

  // The link or payload you want to share with another device
  const payloadToShare = 'solana:Fw35M...?amount=0.01';

  useEffect(() => {
    // Subscribe to successful read events
    const subscription = NfcModule.addNfcReadListener(() => {
      setReadCount((prev) => prev + 1);
      Alert.alert('Success!', 'Another device successfully read your tag!');
    });

    // Cleanup function to ensure NFC service stops when app closes/unmounts
    return () => {
      subscription.remove();
      if (isSharing) {
        NfcModule.stopSharing().catch(console.error);
      }
    };
  }, [isSharing]);

  const toggleSharing = async () => {
    try {
      if (isSharing) {
        await NfcModule.stopSharing();
        setIsSharing(false);
      } else {
        await NfcModule.startSharing(payloadToShare);
        setIsSharing(true);
      }
    } catch (error) {
      Alert.alert('Error', 'Failed to toggle NFC sharing');
      console.error(error);
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.title}>NFC P2P Sharing</Text>
      <Text style={styles.subtitle}>Status: {isSharing ? 'Broadcasting...' : 'Idle'}</Text>
      <Text style={styles.stats}>Read Count: {readCount}</Text>

      <TouchableOpacity
        style={[styles.button, isSharing ? styles.buttonStop : styles.buttonStart]}
        onPress={toggleSharing}
      >
        <Text style={styles.buttonText}>
          {isSharing ? 'Stop Sharing' : 'Start Sharing'}
        </Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#121212',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 20,
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#ffffff',
    marginBottom: 10,
  },
  subtitle: {
    fontSize: 18,
    color: '#aaaaaa',
    marginBottom: 30,
  },
  stats: {
    fontSize: 16,
    color: '#4caf50',
    marginBottom: 40,
  },
  button: {
    paddingHorizontal: 30,
    paddingVertical: 15,
    borderRadius: 25,
    elevation: 3,
  },
  buttonStart: {
    backgroundColor: '#6200ee',
  },
  buttonStop: {
    backgroundColor: '#cf6679',
  },
  buttonText: {
    color: '#ffffff',
    fontSize: 16,
    fontWeight: 'bold',
  },
});