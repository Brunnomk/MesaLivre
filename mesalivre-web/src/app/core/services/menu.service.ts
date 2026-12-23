import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MenuDiaItem {
  id: number;
  restauranteId: number;
  data: string;
  nomePrato: string;
  descricao?: string | null;
  preco: number;
  alergenos?: string | null;
  esgotado: boolean;
  ativo: boolean;
}

export interface CriarMenuDiaPayload {
  restauranteId: number;
  data: string;
  nomePrato: string;
  descricao?: string;
  preco: number;
  alergenos?: string;
}

export interface RestaurantePublicoResponse {
  id: number;
  nome: string;
  endereco?: string | null;
  telefone?: string | null;
  menuDoDia: MenuDiaItem[];
}

@Injectable({ providedIn: 'root' })
export class MenuService {
  private readonly http = inject(HttpClient);
  private readonly baseApi = 'https://mesalivre-api.onrender.com/api';

  listarMenuDia(restauranteId: number, data: string): Observable<MenuDiaItem[]> {
    const params = new HttpParams()
      .set('restauranteId', String(restauranteId))
      .set('data', data);
    return this.http.get<MenuDiaItem[]>(`${this.baseApi}/menu-dia`, { params });
  }

  criarItem(payload: CriarMenuDiaPayload): Observable<MenuDiaItem> {
    return this.http.post<MenuDiaItem>(`${this.baseApi}/menu-dia`, payload);
  }

  atualizarEsgotado(restauranteId: number, id: number, esgotado: boolean): Observable<MenuDiaItem> {
    const params = new HttpParams().set('restauranteId', String(restauranteId));
    return this.http.patch<MenuDiaItem>(
      `${this.baseApi}/menu-dia/${id}/esgotado`,
      { esgotado },
      { params }
    );
  }

  duplicarDeOntem(restauranteId: number, data: string): Observable<MenuDiaItem[]> {
    const params = new HttpParams()
      .set('restauranteId', String(restauranteId))
      .set('data', data);
    return this.http.post<MenuDiaItem[]>(`${this.baseApi}/menu-dia/duplicar-ontem`, null, { params });
  }

  buscarPublico(restauranteId: number, data?: string): Observable<RestaurantePublicoResponse> {
    let params = new HttpParams();
    if (data) {
      params = params.set('data', data);
    }
    return this.http.get<RestaurantePublicoResponse>(
      `${this.baseApi}/public/restaurantes/${restauranteId}`,
      { params }
    );
  }
}
