import { Catalog } from './components/organisms/Catalog';
import { LoginForm } from './components/organisms/LoginForm';
import { useSession } from './hooks/useSession';

export function App() {
  const { session, expired, signIn, signOut } = useSession();

  return session ? (
    <Catalog role={session.role} onSignOut={signOut} />
  ) : (
    <LoginForm expired={expired} onLogin={signIn} />
  );
}
