import {
  Alert,
  Box,
  Button,
  Paper,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import { useLogin } from '../../hooks/useLogin';
import type { Session } from '../../types';
export function LoginForm({
  onLogin,
  expired,
}: {
  onLogin: (session: Session) => void;
  expired: boolean;
}) {
  const {
    username,
    setUsername,
    password,
    setPassword,
    submit,
    isPending,
    isSubmitDisabled,
    error,
  } = useLogin(onLogin);
  return (
    <Paper sx={{ p: 4, maxWidth: 440, mx: 'auto', mt: 8 }}>
      <Typography variant="h4" component="h1" gutterBottom>
        SearchHub
      </Typography>
      <Typography color="text.secondary" sx={{ mb: 3 }}>
        Sign in to search the catalog.
      </Typography>
      <Box component="form" onSubmit={submit}>
        <Stack spacing={2}>
          {expired && (
            <Alert severity="info">
              Your session has ended. Please sign in again.
            </Alert>
          )}
          {error && <Alert severity="error">{error}</Alert>}
          <TextField
            label="Username"
            autoComplete="username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
            fullWidth
          />
          <TextField
            label="Password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            fullWidth
          />
          <Button type="submit" variant="contained" disabled={isSubmitDisabled}>
            {isPending ? 'Signing in…' : 'Sign in'}
          </Button>
        </Stack>
      </Box>
    </Paper>
  );
}
