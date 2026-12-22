import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MesaPublicaDto {
  id: number;
  numero: number;
  capacidade: number;
  localizacao: string | null;
  disponivel: boolean;
}

export interface MenuItemPublicoDto {
  imagemUrl?: string | null;
  id: number;
  nome: string;
  descricao: string | null;
  preco: number;
  categoria: string;
  disponivelHoje: boolean;
}

export interface RestaurantePublicoDto {
  id: number;
  nome: string;
  slug: string;
  endereco: string | null;
  telefone: string | null;
  mesasDisponiveis: MesaPublicaDto[];
  menuDoDia: MenuItemPublicoDto[];
}

@Injectable({
  providedIn: 'root',
})
export class PublicRestauranteService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/public/r';

  buscarPorSlug(slug: string): Observable<RestaurantePublicoDto> {
    return this.http.get<RestaurantePublicoDto>(
      `${this.baseUrl}/${encodeURIComponent(slug.trim().toLowerCase())}`
    );
  }
}
