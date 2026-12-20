import { useCallback, useEffect, useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { setSessionToken, setUnauthorizedHandler } from '../services/api';
import type { Session } from '../types';

export function useSession() {
  const [session, setSession] = useState<Session | null>(null);
  const [expired, setExpired] = useState(false);
  const client = useQueryClient();

  const clearSession = useCallback(
    (isExpired: boolean) => {
      setSessionToken(null);
      setSession(null);
      setExpired(isExpired);
      client.clear();
    },
    [client],
  );

  useEffect(() => {
    setUnauthorizedHandler(() => clearSession(true));
    return () => setUnauthorizedHandler(null);
  }, [clearSession]);

  function signIn(nextSession: Session) {
    setSessionToken(nextSession.accessToken);
    setExpired(false);
    setSession(nextSession);
  }

  function signOut() {
    clearSession(false);
  }

  return { session, expired, signIn, signOut };
}
