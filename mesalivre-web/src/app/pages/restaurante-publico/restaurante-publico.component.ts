import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { MenuService, RestaurantePublicoResponse } from '../../core/services/menu.service';

@Component({
  selector: 'app-restaurante-publico',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './restaurante-publico.component.html',
  styleUrl: './restaurante-publico.component.css'
})
export class RestaurantePublicoComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly menuService = inject(MenuService);

  readonly loading = signal(true);
  readonly erro = signal<string | null>(null);
  readonly dados = signal<RestaurantePublicoResponse | null>(null);

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    const id = Number(idParam);
    if (!idParam || Number.isNaN(id)) {
      this.erro.set('Restaurante inválido.');
      this.loading.set(false);
      return;
    }

    const hoje = new Date().toISOString().slice(0, 10);
    this.menuService.buscarPublico(id, hoje).subscribe({
      next: (res) => {
        this.dados.set(res);
        this.loading.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o menu do dia.');
        this.loading.set(false);
      }
    });
  }
}
