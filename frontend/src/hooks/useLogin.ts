import { useState, type FormEvent } from 'react';
import { useMutation } from '@tanstack/react-query';
import { errorMessage, login } from '../services/api';
import type { Session } from '../types';

export function useLogin(onLogin: (session: Session) => void) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const mutation = useMutation({
    mutationFn: () => login(username.trim(), password),
    onSuccess: onLogin,
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    if (username.trim() && password.trim()) mutation.mutate();
  }

  return {
    username,
    setUsername,
    password,
    setPassword,
    submit,
    isPending: mutation.isPending,
    isSubmitDisabled:
      mutation.isPending || !username.trim() || !password.trim(),
    error: mutation.isError ? errorMessage(mutation.error) : null,
  };
}
