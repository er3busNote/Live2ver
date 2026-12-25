# Web

Vite 기반 React 앱입니다.

```bash
yarn install
yarn dev
yarn build
yarn preview
```

개발 서버는 `http://localhost:5173`에서 실행됩니다. API 주소는 `VITE_API_BASE_URL`로 설정할 수 있으며 기본값은 `http://localhost:8080`입니다.

로그인은 백엔드 `/auth/login` API를 사용합니다. 토큰은 브라우저 `localStorage`에 저장되며, 로그인하지 않은 사용자가 대시보드에 접근하면 로그인 페이지로 이동합니다.
