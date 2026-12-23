import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface CadastroUsuarioRequest {
  nome: string;
  email: string;
  senha: string;
}

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface UsuarioLogado {
  id: number;
  nome: string;
  email: string;
  perfil: 'ADMIN' | string;
  restauranteId?: number | null;
}

export interface AuthResponseDto {
  token?: string;
  usuario?: UsuarioLogado;
  id?: number;
  nome?: string;
  email?: string;
  perfil?: 'ADMIN' | string;
  restauranteId?: number | null;
}

export type OtpPurpose = 'LOGIN' | 'REGISTER' | 'RESET_PASSWORD';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly apiUrl = '/api/auth';

  constructor(private http: HttpClient) {}

  cadastrarUsuario(dados: CadastroUsuarioRequest): Observable<UsuarioLogado> {
    return this.http.post<UsuarioLogado>(`${this.apiUrl}/cadastro`, dados);
  }

  login(dados: LoginRequest): Observable<AuthResponseDto> {
    return this.http.post<AuthResponseDto>(`${this.apiUrl}/login`, dados).pipe(
      tap((res) => this.persistirAuthResponse(res))
    );
  }

  solicitarOtp(email: string, purpose: OtpPurpose = 'LOGIN'): Observable<{ status: string }> {
    return this.http.post<{ status: string }>(`${this.apiUrl}/otp/request`, {
      email: email.trim().toLowerCase(),
      purpose,
    });
  }

  verificarOtp(email: string, purpose: OtpPurpose, code: string): Observable<AuthResponseDto> {
    return this.http
      .post<AuthResponseDto>(`${this.apiUrl}/otp/verify`, {
        email: email.trim().toLowerCase(),
        purpose,
        code: code.trim(),
      })
      .pipe(tap((res) => this.persistirAuthResponse(res)));
  }

  redefinirSenha(email: string, code: string, newPassword: string): Observable<{ status: string }> {
    return this.http.post<{ status: string }>(`${this.apiUrl}/password/reset`, {
      email: email.trim().toLowerCase(),
      code: code.trim(),
      newPassword,
    });
  }

  persistirAuthResponse(res: AuthResponseDto, modoDemo = false): void {
    if (res?.token) {
      localStorage.setItem('authToken', res.token);
    }

    const usuario = res?.usuario ?? (
      res?.id !== undefined && res?.email
        ? {
            id: res.id,
            nome: res.nome ?? '',
            email: res.email,
            perfil: res.perfil ?? 'ADMIN',
            restauranteId: res.restauranteId ?? null,
          }
        : null
    );

    if (usuario) {
      this.salvarSessao(usuario, modoDemo);
    }
  }

  obterToken(): string | null {
    return localStorage.getItem('authToken');
  }

  salvarSessao(usuario: UsuarioLogado, modoDemo = false): void {
    localStorage.setItem('usuarioLogado', JSON.stringify(usuario));
    localStorage.setItem('modoDemo', String(modoDemo));
  }

  obterUsuarioLogado(): UsuarioLogado | null {
    const usuarioSalvo = localStorage.getItem('usuarioLogado');
    if (!usuarioSalvo) {
      return null;
    }

    return JSON.parse(usuarioSalvo) as UsuarioLogado;
  }

  obterRestauranteId(): number | null {
    return this.obterUsuarioLogado()?.restauranteId ?? null;
  }

  estaLogado(): boolean {
    return !!this.obterUsuarioLogado();
  }

  estaEmModoDemo(): boolean {
    return localStorage.getItem('modoDemo') === 'true';
  }

  sair(): void {
    localStorage.removeItem('usuarioLogado');
    localStorage.removeItem('modoDemo');
    localStorage.removeItem('authToken');
  }
}
