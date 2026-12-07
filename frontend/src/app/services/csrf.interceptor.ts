import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { switchMap } from 'rxjs';

interface CsrfResponse {
  token: string;
  headerName: string;
}

export const csrfInterceptor: HttpInterceptorFn = (req, next) => {

  if (
    !req.url.startsWith('/api/') ||
    ['GET', 'HEAD', 'OPTIONS'].includes(req.method) ||
    req.headers.has('X-XSRF-TOKEN')
  ) {
    return next(req);
  }

  const http = inject(HttpClient);

  return http.get<CsrfResponse>('/api/auth/csrf').pipe(
    switchMap(csrf =>
      next(req.clone({
        setHeaders: {
          [csrf.headerName]: csrf.token
        }
      }))
    )
  );
};
