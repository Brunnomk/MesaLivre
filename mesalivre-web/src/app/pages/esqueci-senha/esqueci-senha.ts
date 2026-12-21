import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-esqueci-senha',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './esqueci-senha.html',
  styleUrl: './esqueci-senha.scss',
})
export class EsqueciSenha {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

  email = '';
  codigo = '';
  novaSenha = '';
  etapa: 'SOLICITAR' | 'REDEFINIR' = 'SOLICITAR';
  carregando = false;
  mensagem = '';
  erro = '';

  solicitarCodigo(): void {
    this.erro = '';
    this.mensagem = '';

    if (!this.email.trim()) {
      this.erro = 'Informe seu e-mail.';
      return;
    }

    this.carregando = true;
    this.cdr.detectChanges();

    this.authService
      .solicitarOtp(this.email.trim(), 'RESET_PASSWORD')
      .pipe(
        finalize(() => {
          this.carregando = false;
          this.cdr.detectChanges();
        }),
      )
      .subscribe({
        next: () => {
          this.etapa = 'REDEFINIR';
          this.mensagem = 'Código enviado para o seu e-mail.';
          this.cdr.detectChanges();
        },
        error: (err) => {
          this.erro = err?.error?.error || 'Não foi possível enviar o código.';
          this.cdr.detectChanges();
        },
      });
  }

  redefinirSenha(): void {
    this.erro = '';
    this.mensagem = '';

    if (!this.codigo.trim() || this.novaSenha.length < 6) {
      this.erro = 'Informe o código e uma nova senha com pelo menos 6 caracteres.';
      return;
    }

    this.carregando = true;
    this.cdr.detectChanges();

    this.authService
      .redefinirSenha(this.email.trim(), this.codigo.trim(), this.novaSenha)
      .pipe(
        finalize(() => {
          this.carregando = false;
          this.cdr.detectChanges();
        }),
      )
      .subscribe({
        next: () => {
          this.mensagem = 'Senha atualizada com sucesso. Redirecionando para o login...';
          this.cdr.detectChanges();
          setTimeout(() => this.router.navigate(['/login']), 1200);
        },
        error: (err) => {
          this.erro = err?.error?.error || 'Código inválido ou expirado.';
          this.cdr.detectChanges();
        },
      });
  }
}
