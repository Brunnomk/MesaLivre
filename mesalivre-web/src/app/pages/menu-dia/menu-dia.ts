import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { Restaurante } from '../../core/models/restaurante.model';
import { RestauranteService } from '../../core/services/restaurante.service';
import {
  CriarMenuDiaPayload,
  MenuDiaItem,
  MenuService,
} from '../../core/services/menu.service';

export interface MenuDiaViewItem extends MenuDiaItem {
  nome: string;
  categoria: string;
  disponivelHoje: boolean;
  imagemUrl?: string | null;
}

@Component({
  selector: 'app-menu-dia',
  imports: [Sidebar, FormsModule],
  templateUrl: './menu-dia.html',
  styleUrl: './menu-dia.scss',
})
export class MenuDia implements OnInit {
  restaurantes: Restaurante[] = [];
  restauranteSelecionadoId: number | null = 3;
  dataSelecionada = new Date().toISOString().slice(0, 10);
  itens: MenuDiaViewItem[] = [];

  carregando = false;
  salvando = false;
  erro = '';
  selectedFile: File | null = null;
  previewUrl: string | null = null;

  novoItem = {
    nome: '',
    descricao: '',
    preco: 0,
    categoria: 'PRATO_DO_DIA',
    alergenos: '',
    disponivelHoje: true,
    ordem: 0,
  };

  copiado = false;

  get urlPublica(): string {
    const id = this.restauranteSelecionadoId ?? 3;
    return `${window.location.origin}/r/${id}`;
  }

  get qrCodeUrl(): string {
    return `https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=${encodeURIComponent(this.urlPublica)}`;
  }

  copiarLinkPublico(): void {
    navigator.clipboard?.writeText(this.urlPublica);
    this.copiado = true;
    setTimeout(() => (this.copiado = false), 2000);
  }

  constructor(
    private restauranteService: RestauranteService,
    private menuService: MenuService,
    private cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.carregarRestaurantes();
  }

  carregarRestaurantes(): void {
    this.restauranteService.listarRestaurantes().subscribe({
      next: (resposta: unknown) => {
        const lista = Array.isArray(resposta)
          ? resposta
          : ((resposta as { content?: Restaurante[] })?.content ?? []);
        this.restaurantes = lista;
        if (this.restaurantes.length > 0) {
          const atual = this.restaurantes.find((r) => r.id === this.restauranteSelecionadoId);
          this.restauranteSelecionadoId = atual ? atual.id : this.restaurantes[0].id;
        }
        this.carregarMenu();
      },
      error: (err: unknown) => {
        console.error('Erro ao carregar restaurantes:', err);
        this.erro = 'Não foi possível carregar os restaurantes.';
        this.carregarMenu();
      },
    });
  }

  aoTrocarRestaurante(): void {
    this.carregarMenu();
  }

  carregarMenu(): void {
    if (!this.restauranteSelecionadoId) return;
    this.carregando = true;
    this.erro = '';

    this.menuService.listarMenuDia(this.restauranteSelecionadoId, this.dataSelecionada).subscribe({
      next: (lista) => {
        this.itens = (lista ?? []).map((item) => ({
          ...item,
          nome: item.nomePrato,
          categoria: item.alergenos || 'PRATO_DO_DIA',
          disponivelHoje: item.ativo && !item.esgotado,
          imagemUrl: null,
        }));
        this.carregando = false;
        this.cdr.detectChanges();
      },
      error: (err: unknown) => {
        console.error('Erro ao carregar menu:', err);
        this.erro = 'Erro ao carregar o menu do dia.';
        this.carregando = false;
        this.cdr.detectChanges();
      },
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedFile = file;
    if (this.previewUrl) {
      URL.revokeObjectURL(this.previewUrl);
    }
    this.previewUrl = file ? URL.createObjectURL(file) : null;
  }

  adicionarItem(): void {
    if (!this.restauranteSelecionadoId || !this.novoItem.nome.trim()) return;
    this.salvando = true;
    this.erro = '';

    const payload: CriarMenuDiaPayload = {
      restauranteId: this.restauranteSelecionadoId,
      data: this.dataSelecionada,
      nomePrato: this.novoItem.nome.trim(),
      descricao: this.novoItem.descricao.trim() || undefined,
      preco: Number(this.novoItem.preco) || 0,
      alergenos: this.novoItem.alergenos.trim() || this.novoItem.categoria || undefined,
    };

    this.menuService.criarItem(payload).subscribe({
      next: () => {
        this.salvando = false;
        this.novoItem.nome = '';
        this.novoItem.descricao = '';
        this.novoItem.preco = 0;
        this.novoItem.alergenos = '';
        this.selectedFile = null;
        if (this.previewUrl) {
          URL.revokeObjectURL(this.previewUrl);
          this.previewUrl = null;
        }
        this.carregarMenu();
      },
      error: (err: unknown) => {
        console.error('Erro ao criar item do menu:', err);
        this.erro = 'Erro ao adicionar item ao menu do dia.';
        this.salvando = false;
        this.cdr.detectChanges();
      },
    });
  }

  alternarDisponibilidade(item: MenuDiaViewItem): void {
    if (!this.restauranteSelecionadoId) return;
    const novoEsgotado = !item.esgotado;

    this.menuService.atualizarEsgotado(this.restauranteSelecionadoId, item.id, novoEsgotado).subscribe({
      next: (atualizado) => {
        item.esgotado = atualizado.esgotado;
        item.ativo = atualizado.ativo;
        item.disponivelHoje = atualizado.ativo && !atualizado.esgotado;
        this.cdr.detectChanges();
      },
      error: (err: unknown) => {
        console.error('Erro ao atualizar disponibilidade:', err);
        this.erro = 'Erro ao atualizar disponibilidade do item.';
        this.cdr.detectChanges();
      },
    });
  }

  excluirItem(item: MenuDiaViewItem): void {
    if (!this.restauranteSelecionadoId) return;
    this.menuService.atualizarEsgotado(this.restauranteSelecionadoId, item.id, true).subscribe({
      next: () => {
        this.itens = this.itens.filter((i) => i.id !== item.id);
        this.cdr.detectChanges();
      },
      error: (err: unknown) => {
        console.error('Erro ao remover item:', err);
        this.erro = 'Não foi possível remover o item.';
        this.cdr.detectChanges();
      },
    });
  }

  duplicarDeOntem(): void {
    if (!this.restauranteSelecionadoId) return;
    this.carregando = true;
    this.erro = '';

    this.menuService.duplicarDeOntem(this.restauranteSelecionadoId, this.dataSelecionada).subscribe({
      next: () => {
        this.carregarMenu();
      },
      error: (err: unknown) => {
        console.error('Erro ao duplicar menu de ontem:', err);
        this.erro = 'Erro ao duplicar itens de ontem.';
        this.carregando = false;
        this.cdr.detectChanges();
      },
    });
  }
}
