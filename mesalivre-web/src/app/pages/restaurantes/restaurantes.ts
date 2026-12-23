import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { Restaurante } from '../../core/models/restaurante.model';
import { RestauranteService } from '../../core/services/restaurante.service';
import { MenuService, MenuDiaItem } from '../../core/services/menu.service';

@Component({
  selector: 'app-restaurantes',
  imports: [Sidebar, FormsModule, RouterLink],
  templateUrl: './restaurantes.html',
  styleUrl: './restaurantes.scss',
})
export class Restaurantes implements OnInit {
  restaurantes: Restaurante[] = [];
  restaurantesFiltrados: Restaurante[] = [];

  filtroNome = '';
  filtroStatus = '';

  menuRestauranteSelecionado: Restaurante | null = null;
  menuData = new Date().toISOString().slice(0, 10);
  menuItens: MenuDiaItem[] = [];
  menuCarregando = false;
  menuMensagem = '';
  novoPratoNome = '';
  novoPratoDescricao = '';
  novoPratoPreco: number | null = null;
  novoPratoAlergenos = '';

  constructor(
    private restauranteService: RestauranteService,
    private cdr: ChangeDetectorRef,
    private menuService: MenuService,
  ) {}

  ngOnInit(): void {
    this.carregarRestaurantes();
  }

  carregarRestaurantes(): void {
    this.restauranteService.listarRestaurantes().subscribe({
      next: (resposta: any) => {
        console.log('Resposta vinda do backend:', resposta);

        const lista = Array.isArray(resposta) ? resposta : (resposta?.content ?? []);

        this.restaurantes = lista.map((restaurante: any) => ({
          ...restaurante,
          status: restaurante.status ?? 'ATIVO',
          mesas: restaurante.mesas ?? 0,
        }));

        this.restaurantesFiltrados = [...this.restaurantes];

        console.log('Restaurantes carregados:', this.restaurantes);
        console.log('Restaurantes filtrados:', this.restaurantesFiltrados);

        this.cdr.detectChanges();
      },
      error: (erro) => {
        console.error('Erro ao carregar restaurantes:', erro);
      },
    });
  }

  aplicarFiltros(): void {
    const nomeFiltro = this.filtroNome.toLowerCase().trim();

    this.restaurantesFiltrados = this.restaurantes.filter((restaurante) => {
      const nome = restaurante.nome?.toLowerCase() ?? '';

      const nomeCorresponde = nome.includes(nomeFiltro);

      const statusCorresponde = this.filtroStatus ? restaurante.status === this.filtroStatus : true;

      return nomeCorresponde && statusCorresponde;
    });

    this.cdr.detectChanges();
  }

  limparFiltros(): void {
    this.filtroNome = '';
    this.filtroStatus = '';
    this.restaurantesFiltrados = [...this.restaurantes];

    this.cdr.detectChanges();
  }

  excluirRestaurante(restaurante: Restaurante): void {
    const confirmarExclusao = confirm(`Deseja realmente excluir ${restaurante.nome}?`);

    if (!confirmarExclusao) {
      return;
    }

    this.restauranteService.excluirRestaurante(restaurante.id).subscribe({
      next: () => {
        this.carregarRestaurantes();
      },
      error: (erro) => {
        console.error('Erro ao excluir restaurante:', erro);
      },
    });
  }

  getStatusLabel(status: Restaurante['status'] | undefined): string {
    const labels: Record<string, string> = {
      ATIVO: 'Ativo',
      INATIVO: 'Inativo',
      MANUTENCAO: 'Manutenção',
    };

    return labels[status ?? 'ATIVO'] ?? 'Ativo';
  }

  getStatusClass(status: Restaurante['status'] | undefined): string {
    const classes: Record<string, string> = {
      ATIVO: 'active',
      INATIVO: 'inactive',
      MANUTENCAO: 'maintenance',
    };

    return classes[status ?? 'ATIVO'] ?? 'active';
  }

  abrirMenuDia(restaurante: Restaurante): void {
    this.menuRestauranteSelecionado = restaurante;
    this.menuMensagem = '';
    this.carregarMenuDia();
  }

  fecharMenuDia(): void {
    this.menuRestauranteSelecionado = null;
    this.menuItens = [];
    this.menuMensagem = '';
  }

  carregarMenuDia(): void {
    if (!this.menuRestauranteSelecionado) return;
    this.menuCarregando = true;
    this.menuService.listarMenuDia(this.menuRestauranteSelecionado.id, this.menuData).subscribe({
      next: (itens) => {
        this.menuItens = itens;
        this.menuCarregando = false;
        this.cdr.detectChanges();
      },
      error: (erro) => {
        console.error('Erro ao carregar menu do dia:', erro);
        this.menuCarregando = false;
        this.cdr.detectChanges();
      },
    });
  }

  criarPrato(): void {
    if (!this.menuRestauranteSelecionado || !this.novoPratoNome.trim() || this.novoPratoPreco == null) return;
    this.menuService.criarItem({
      restauranteId: this.menuRestauranteSelecionado.id,
      data: this.menuData,
      nomePrato: this.novoPratoNome.trim(),
      descricao: this.novoPratoDescricao.trim() || undefined,
      preco: Number(this.novoPratoPreco),
      alergenos: this.novoPratoAlergenos.trim() || undefined,
    }).subscribe({
      next: () => {
        this.novoPratoNome = '';
        this.novoPratoDescricao = '';
        this.novoPratoPreco = null;
        this.novoPratoAlergenos = '';
        this.menuMensagem = 'Prato adicionado.';
        this.carregarMenuDia();
      },
      error: (erro) => console.error('Erro ao criar prato:', erro),
    });
  }

  alternarEsgotado(item: MenuDiaItem): void {
    if (!this.menuRestauranteSelecionado) return;
    this.menuService.atualizarEsgotado(this.menuRestauranteSelecionado.id, item.id, !item.esgotado).subscribe({
      next: (atualizado) => {
        this.menuItens = this.menuItens.map((i) => (i.id === atualizado.id ? atualizado : i));
        this.cdr.detectChanges();
      },
      error: (erro) => console.error('Erro ao atualizar esgotado:', erro),
    });
  }

  duplicarDeOntem(): void {
    if (!this.menuRestauranteSelecionado) return;
    this.menuService.duplicarDeOntem(this.menuRestauranteSelecionado.id, this.menuData).subscribe({
      next: (itens) => {
        this.menuMensagem = itens.length ? `${itens.length} prato(s) duplicado(s).` : 'Sem itens de ontem para duplicar.';
        this.carregarMenuDia();
      },
      error: (erro) => console.error('Erro ao duplicar menu de ontem:', erro),
    });
  }

  urlMenuPublico(restauranteId: number): string {
    return `${window.location.origin}/r/${restauranteId}`;
  }

  qrCodeUrl(restauranteId: number): string {
    const url = encodeURIComponent(this.urlMenuPublico(restauranteId));
    return `https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=${url}`;
  }
}
