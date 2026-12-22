import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import * as QRCode from 'qrcode';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { Restaurante } from '../../core/models/restaurante.model';
import { RestauranteService } from '../../core/services/restaurante.service';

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

  qrDataUrl: string | null = null;
  qrSlugAtivo: string | null = null;
  qrNomeAtivo: string | null = null;
  linkCopiadoId: number | null = null;

  constructor(
    private restauranteService: RestauranteService,
    private cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    this.carregarRestaurantes();
  }

  carregarRestaurantes(): void {
    this.restauranteService.listarRestaurantes().subscribe({
      next: (resposta: any) => {
        const lista = Array.isArray(resposta) ? resposta : (resposta?.content ?? []);

        this.restaurantes = lista.map((restaurante: any) => ({
          ...restaurante,
          status: restaurante.status ?? 'ATIVO',
          mesas: restaurante.mesas ?? 0,
        }));

        this.restaurantesFiltrados = [...this.restaurantes];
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
    if (!confirmarExclusao) return;

    this.restauranteService.excluirRestaurante(restaurante.id).subscribe({
      next: () => this.carregarRestaurantes(),
      error: (erro) => console.error('Erro ao excluir restaurante:', erro),
    });
  }

  getSlug(restaurante: any): string {
    const raw = restaurante?.slug ?? restaurante?.nome ?? String(restaurante?.id ?? '');
    return String(raw)
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  getPublicUrl(restaurante: any): string {
    return `${window.location.origin}/r/${this.getSlug(restaurante)}`;
  }

  async copiarLink(restaurante: Restaurante): Promise<void> {
    const url = this.getPublicUrl(restaurante);
    try {
      await navigator.clipboard.writeText(url);
      this.linkCopiadoId = restaurante.id;
      this.cdr.detectChanges();
      setTimeout(() => {
        if (this.linkCopiadoId === restaurante.id) {
          this.linkCopiadoId = null;
          this.cdr.detectChanges();
        }
      }, 2000);
    } catch (erro) {
      console.error('Erro ao copiar link:', erro);
    }
  }

  async abrirQrCode(restaurante: Restaurante): Promise<void> {
    const slug = this.getSlug(restaurante);
    const url = this.getPublicUrl(restaurante);
    try {
      this.qrDataUrl = await QRCode.toDataURL(url, {
        width: 320,
        margin: 2,
        errorCorrectionLevel: 'M',
      });
      this.qrSlugAtivo = slug;
      this.qrNomeAtivo = restaurante.nome;
      this.cdr.detectChanges();
    } catch (erro) {
      console.error('Erro ao gerar QR Code:', erro);
    }
  }

  fecharQrCode(): void {
    this.qrDataUrl = null;
    this.qrSlugAtivo = null;
    this.qrNomeAtivo = null;
    this.cdr.detectChanges();
  }

  baixarQrPng(): void {
    if (!this.qrDataUrl || !this.qrSlugAtivo) return;
    const link = document.createElement('a');
    link.href = this.qrDataUrl;
    link.download = `qrcode-${this.qrSlugAtivo}.png`;
    link.click();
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
}
