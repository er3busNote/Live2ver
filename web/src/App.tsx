import { useEffect, useState } from "react";
import { AuthProvider, useAuth } from "@/providers/AuthProvider";
import { LoginPage } from "@/pages/LoginPage";

function AppContent() {
  const [path, setPath] = useState(window.location.pathname);
  const { tokens, logout } = useAuth();

  useEffect(() => {
    const update = () => setPath(window.location.pathname);
    window.addEventListener("popstate", update);
    return () => window.removeEventListener("popstate", update);
  }, []);

  const navigate = (to: string) => {
    window.history.pushState({}, "", to);
    setPath(window.location.pathname);
  };

  useEffect(() => {
    if (path.startsWith("/dashboard") && !tokens) navigate(`/login?callbackUrl=${encodeURIComponent(path)}`);
  }, [path, tokens]);

  return (
    <div className="min-h-screen p-8 sm:p-16">
      <header className="mx-auto flex max-w-4xl items-center justify-between border-b pb-4">
        <a href="/" onClick={(event) => { event.preventDefault(); navigate("/"); }} className="font-semibold">Live2ver</a>
        <nav className="flex gap-5 text-sm">
          <a href="/about" onClick={(event) => { event.preventDefault(); navigate("/about"); }}>소개</a>
          {tokens ? <button onClick={() => { logout(); navigate("/"); }}>로그아웃</button> : <a href="/login" onClick={(event) => { event.preventDefault(); navigate("/login"); }}>로그인</a>}
          <a href="/dashboard" onClick={(event) => { event.preventDefault(); navigate("/dashboard"); }}>대시보드</a>
        </nav>
      </header>
      <main className="mx-auto max-w-4xl py-12">
        {path === "/login" ? <LoginPage navigate={navigate} /> :
          path === "/dashboard" ? <h1 className="text-2xl">대시보드</h1> :
          path === "/about" ? <h1 className="text-2xl">Live2ver 소개</h1> :
          <section><h1 className="mb-3 text-3xl font-semibold">Live2ver</h1><p>라이브 콘텐츠 관리 서비스</p></section>}
      </main>
    </div>
  );
}

export default function App() {
  return <AuthProvider><AppContent /></AuthProvider>;
}
