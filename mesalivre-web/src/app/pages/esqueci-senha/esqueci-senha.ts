import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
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
    this.authService.solicitarOtp(this.email, 'RESET_PASSWORD').subscribe({
      next: () => {
        this.carregando = false;
        this.etapa = 'REDEFINIR';
        this.mensagem = 'Código enviado para o seu e-mail.';
      },
      error: (err) => {
        this.carregando = false;
        this.erro = err?.error?.error || 'Não foi possível enviar o código.';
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
    this.authService.redefinirSenha(this.email, this.codigo, this.novaSenha).subscribe({
      next: () => {
        this.carregando = false;
        this.mensagem = 'Senha atualizada com sucesso. Redirecionando para o login...';
        setTimeout(() => this.router.navigate(['/login']), 1200);
      },
      error: (err) => {
        this.carregando = false;
        this.erro = err?.error?.error || 'Código inválido ou expirado.';
      },
    });
  }
}
