import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { Restaurante } from '../../core/models/restaurante.model';
import { RestauranteService } from '../../core/services/restaurante.service';
import { MenuItemDto, MenuItemPayload, MenuService } from '../../core/services/menu.service';

@Component({
  selector: 'app-menu-dia',
  imports: [Sidebar, FormsModule],
  templateUrl: './menu-dia.html',
  styleUrl: './menu-dia.scss',
})
export class MenuDia implements OnInit {
  restaurantes: Restaurante[] = [];
  restauranteSelecionadoId: number | null = null;
  itens: MenuItemDto[] = [];

  carregando = false;
  salvando = false;
  erro = '';

  novoItem: MenuItemPayload = {
    nome: '',
    descricao: '',
    preco: 0,
    categoria: 'PRATO_DO_DIA',
    disponivelHoje: true,
    ordem: 0,
  };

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
      next: (resposta: any) => {
        const lista = Array.isArray(resposta) ? resposta : (resposta?.content ?? []);
        this.restaurantes = lista;
        if (this.restaurantes.length > 0) {
          this.restauranteSelecionadoId = this.restaurantes[0].id;
          this.carregarMenu();
        }
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erro ao carregar restaurantes:', err);
        this.erro = 'Não foi possível carregar os restaurantes.';
        this.cdr.detectChanges();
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

    this.menuService.listar(this.restauranteSelecionadoId).subscribe({
      next: (lista) => {
        this.itens = lista;
        this.carregando = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erro ao carregar menu:', err);
        this.erro = 'Erro ao carregar o menu do dia.';
        this.carregando = false;
        this.cdr.detectChanges();
      },
    });
  }

  
  selectedFile: File | null = null;
  previewUrl: string | null = null;

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedFile = file;

    if (this.previewUrl) {
      URL.revokeObjectURL(this.previewUrl);
      this.previewUrl = null;
    }
    if (file) {
      this.previewUrl = URL.createObjectURL(file);
    }
  }

  adicionarItem(): void {
    if (!this.restauranteSelecionadoId || !this.novoItem.nome.trim() || this.novoItem.preco <= 0) {
      return;
    }

    this.salvando = true;
    this.erro = '';

    const payload: MenuItemPayload = {
      nome: this.novoItem.nome.trim(),
      descricao: this.novoItem.descricao?.trim() || null,
      preco: Number(this.novoItem.preco),
      categoria: this.novoItem.categoria || 'PRATO_DO_DIA',
      disponivelHoje: this.novoItem.disponivelHoje ?? true,
      ordem: Number(this.novoItem.ordem ?? 0),
    };

    this.menuService.criar(this.restauranteSelecionadoId, payload).subscribe({
      next: (criado: any) => {
        const finalize = () => {
          this.novoItem = {
            nome: '',
            descricao: '',
            preco: 0,
            categoria: 'PRATO_DO_DIA',
            disponivelHoje: true,
            ordem: 0,
          };
          this.selectedFile = null;
          if (this.previewUrl) {
            URL.revokeObjectURL(this.previewUrl);
            this.previewUrl = null;
          }
          this.salvando = false;
          this.carregarMenu();
        };

        if (this.selectedFile && criado?.id) {
          this.menuService.uploadImagem(criado.id, this.selectedFile).subscribe({
            next: () => finalize(),
            error: (err) => {
              console.error('Erro ao enviar imagem:', err);
              finalize();
            },
          });
        } else {
          finalize();
        }
      },
      error: (err) => {
        console.error('Erro ao adicionar item:', err);
        this.erro = 'Não foi possível adicionar o item.';
        this.salvando = false;
        this.cdr.detectChanges();
      },
    });
  }

  alternarDisponibilidade(item: MenuItemDto): void {
    const novoEstado = !item.disponivelHoje;
    this.menuService.alternarDisponibilidade(item.id, novoEstado).subscribe({
      next: (atualizado) => {
        item.disponivelHoje = atualizado.disponivelHoje;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erro ao alternar disponibilidade:', err);
        this.erro = 'Não foi possível atualizar a disponibilidade.';
        this.cdr.detectChanges();
      },
    });
  }

  excluirItem(item: MenuItemDto): void {
    if (!confirm(`Remover "${item.nome}" do menu?`)) return;

    this.menuService.excluir(item.id).subscribe({
      next: () => this.carregarMenu(),
      error: (err) => {
        console.error('Erro ao excluir item:', err);
        this.erro = 'Não foi possível excluir o item.';
        this.cdr.detectChanges();
      },
    });
  }
}
