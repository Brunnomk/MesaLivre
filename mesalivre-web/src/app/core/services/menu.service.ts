import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MenuItemDto {
  id: number;
  imagemUrl?: string | null;
  nome: string;
  descricao: string | null;
  preco: number;
  categoria: string;
  disponivelHoje: boolean;
  ordem: number;
}

export interface MenuItemPayload {
  nome: string;
  descricao?: string | null;
  preco: number;
  categoria?: string;
  disponivelHoje?: boolean;
  ordem?: number;
}

@Injectable({
  providedIn: 'root',
})
export class MenuService {
  private readonly http = inject(HttpClient);

  listar(restauranteId: number): Observable<MenuItemDto[]> {
    return this.http.get<MenuItemDto[]>(`/api/restaurantes/${restauranteId}/menu`);
  }

  criar(restauranteId: number, payload: MenuItemPayload): Observable<MenuItemDto> {
    return this.http.post<MenuItemDto>(`/api/restaurantes/${restauranteId}/menu`, payload);
  }

  atualizar(id: number, payload: Partial<MenuItemPayload>): Observable<MenuItemDto> {
    return this.http.put<MenuItemDto>(`/api/menu/${id}`, payload);
  }

  alternarDisponibilidade(id: number, disponivelHoje: boolean): Observable<MenuItemDto> {
    return this.http.patch<MenuItemDto>(`/api/menu/${id}/disponibilidade`, { disponivelHoje });
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`/api/menu/${id}`);
  }

  uploadImagem(itemId: number, file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<{ imagemUrl: string }>(`/api/menu/${itemId}/imagem`, formData);
  }
}
