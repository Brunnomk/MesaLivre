import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  PublicRestauranteService,
  RestaurantePublicoDto,
} from '../../core/services/public-restaurante.service';

@Component({
  selector: 'app-restaurante-publico',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './restaurante-publico.html',
  styleUrl: './restaurante-publico.scss',
})
export class RestaurantePublico implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly publicService = inject(PublicRestauranteService);

  restaurante: RestaurantePublicoDto | null = null;
  carregando = true;
  erro = '';

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug') ?? '';
    if (!slug.trim()) {
      this.carregando = false;
      this.erro = 'Restaurante não encontrado.';
      return;
    }

    this.publicService.buscarPorSlug(slug).subscribe({
      next: (data) => {
        this.restaurante = data;
        this.carregando = false;
      },
      error: (err) => {
        this.carregando = false;
        this.erro =
          err?.status === 404
            ? 'Restaurante não encontrado.'
            : 'Não foi possível carregar as informações agora.';
      },
    });
  }
}
