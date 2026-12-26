import { useState, type FormEvent } from "react";
import { useAuth } from "@/providers/AuthProvider";

export function LoginPage({ navigate }: { navigate: (to: string) => void }) {
  const { login } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await login({ email, password });
      const callbackUrl = new URLSearchParams(window.location.search).get("callbackUrl");
      navigate(callbackUrl?.startsWith("/") ? callbackUrl : "/dashboard");
    } catch {
      setError("로그인에 실패했습니다. 이메일과 비밀번호를 확인해주세요.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="max-w-sm">
      <h1 className="mb-6 text-2xl font-semibold">로그인</h1>
      <form onSubmit={submit} className="grid gap-4">
        <label className="grid gap-1">
          이메일
          <input
            required
            type="email"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            className="rounded border px-3 py-2"
          />
        </label>
        <label className="grid gap-1">
          비밀번호
          <input
            required
            minLength={6}
            type="password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            className="rounded border px-3 py-2"
          />
        </label>
        {error && <p role="alert" className="text-red-600">{error}</p>}
        <button disabled={busy} className="rounded bg-black px-4 py-2 text-white disabled:opacity-50">
          {busy ? "로그인 중..." : "로그인"}
        </button>
      </form>
    </section>
  );
}
