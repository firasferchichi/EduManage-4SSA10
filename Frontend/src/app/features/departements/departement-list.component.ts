import { ChangeDetectionStrategy, Component, HostListener, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiError, Departement } from '../../core/models/enseignant.models';
import { DepartementService } from '../../core/services/departement.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService } from '../../core/services/confirm.service';
import { IconComponent } from '../../shared/icon.component';

const COULEURS = ['#1d4ed8', '#0e7490', '#7c3aed', '#be185d', '#b45309', '#15803d', '#334155'];

@Component({
  selector: 'app-departement-list',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, IconComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page-header">
      <div>
        <h1>Départements</h1>
        <p>Structure pédagogique de l’établissement et rattachement des enseignants.</p>
      </div>
      <button type="button" class="btn btn-primary" (click)="ouvrir()">
        <app-icon name="plus" [size]="16" /> Nouveau département
      </button>
    </div>

    @if (error()) {
      <div class="alert error"><app-icon name="alert" /> {{ error() }}</div>
    }

    @if (loading()) {
      <div class="grid-cards">
        @for (i of [1, 2, 3]; track i) {
          <div class="card dept-card">
            <div class="skeleton" style="width:48px;height:48px;border-radius:12px"></div>
            <div class="skeleton" style="width:60%"></div>
            <div class="skeleton" style="width:90%"></div>
          </div>
        }
      </div>
    } @else if (departements().length === 0 && !error()) {
      <div class="card">
        <div class="empty">
          <div class="empty-icon"><app-icon name="building" [size]="26" /></div>
          <h3>Aucun département</h3>
          <p>Créez les départements avant d’y rattacher des enseignants.</p>
          <button type="button" class="btn btn-primary" (click)="ouvrir()"><app-icon name="plus" [size]="16" /> Créer un département</button>
        </div>
      </div>
    } @else {
      <div class="grid-cards">
        @for (d of departements(); track d.id; let i = $index) {
          <div class="card dept-card">
            <div class="dept-top">
              <span class="dept-code" [style.background]="couleur(i)">{{ d.code.slice(0, 4) }}</span>
              <div>
                <button type="button" class="icon-btn" title="Modifier" (click)="ouvrir(d)"><app-icon name="edit" [size]="17" /></button>
                <button type="button" class="icon-btn danger" title="Supprimer" (click)="supprimer(d)"><app-icon name="trash" [size]="17" /></button>
              </div>
            </div>
            <div>
              <h3>{{ d.nom }}</h3>
              <p>{{ d.description || 'Aucune description' }}</p>
            </div>
            <div class="dept-foot">
              <span class="muted" style="display:inline-flex;align-items:center;gap:6px">
                <app-icon name="users" [size]="15" /> {{ d.nombreEnseignants }} enseignant(s)
              </span>
              <a class="btn btn-ghost btn-sm" routerLink="/enseignants">Voir <app-icon name="chevron-right" [size]="14" /></a>
            </div>
          </div>
        }
      </div>
    }

    <!-- ===================== Modal création / modification ===================== -->
    @if (modalOuvert()) {
      <div class="backdrop" (click)="fermer()">
        <form class="modal" [formGroup]="form" (ngSubmit)="enregistrer()" (click)="$event.stopPropagation()" novalidate>
          <div class="modal-header">
            <span class="modal-icon info"><app-icon name="building" [size]="20" /></span>
            <div>
              <h3>{{ edition() ? 'Modifier le département' : 'Nouveau département' }}</h3>
              <p>Le code est court et unique (ex : INFO, MATH).</p>
            </div>
          </div>
          <div class="modal-body" style="display:flex;flex-direction:column;gap:14px">
            @if (formError()) {
              <div class="alert error" style="margin:0"><app-icon name="alert" /> {{ formError() }}</div>
            }
            <div class="form-grid" style="grid-template-columns:140px 1fr">
              <div class="field">
                <label for="code">Code<span class="req">*</span></label>
                <input id="code" class="input mono" formControlName="code" maxlength="20" placeholder="INFO"
                       [class.invalid]="form.controls.code.invalid && form.controls.code.touched" style="text-transform:uppercase" />
              </div>
              <div class="field">
                <label for="nomDep">Nom<span class="req">*</span></label>
                <input id="nomDep" class="input" formControlName="nom" placeholder="Informatique"
                       [class.invalid]="form.controls.nom.invalid && form.controls.nom.touched" />
              </div>
            </div>
            <div class="field">
              <label for="description">Description</label>
              <textarea id="description" class="textarea" formControlName="description" maxlength="255"
                        placeholder="Domaines couverts par le département"></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" (click)="fermer()">Annuler</button>
            <button type="submit" class="btn btn-primary" [disabled]="saving()">
              @if (saving()) { <span class="spinner"></span> } @else { <app-icon name="check" [size]="16" /> }
              {{ edition() ? 'Enregistrer' : 'Créer' }}
            </button>
          </div>
        </form>
      </div>
    }
  `,
})
export class DepartementListComponent implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(DepartementService);
  private toast = inject(ToastService);
  private confirm = inject(ConfirmService);

  departements = signal<Departement[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);

  modalOuvert = signal(false);
  edition = signal<Departement | null>(null);
  saving = signal(false);
  formError = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    code: ['', [Validators.required, Validators.maxLength(20)]],
    nom: ['', [Validators.required, Validators.maxLength(100)]],
    description: [''],
  });

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.service.getAll().subscribe({
      next: list => {
        this.departements.set(list);
        this.loading.set(false);
      },
      error: (err: ApiError) => {
        this.error.set(err.message);
        this.loading.set(false);
      },
    });
  }

  couleur(i: number) {
    return COULEURS[i % COULEURS.length];
  }

  ouvrir(d?: Departement) {
    this.edition.set(d ?? null);
    this.formError.set(null);
    this.form.reset({ code: d?.code ?? '', nom: d?.nom ?? '', description: d?.description ?? '' });
    this.modalOuvert.set(true);
  }

  @HostListener('document:keydown.escape')
  fermer() {
    this.modalOuvert.set(false);
  }

  enregistrer() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body = { code: v.code.trim().toUpperCase(), nom: v.nom.trim(), description: v.description || null };
    const edit = this.edition();
    this.saving.set(true);
    const req$ = edit ? this.service.update(edit.id, body) : this.service.create(body);
    req$.subscribe({
      next: saved => {
        this.saving.set(false);
        this.modalOuvert.set(false);
        this.departements.update(list =>
          (edit ? list.map(x => (x.id === saved.id ? saved : x)) : [...list, saved]).sort((a, b) => a.nom.localeCompare(b.nom))
        );
        this.toast.success(edit ? 'Département modifié.' : `Département ${saved.code} créé.`);
      },
      error: (err: ApiError) => {
        this.saving.set(false);
        this.formError.set(err.message);
      },
    });
  }

  async supprimer(d: Departement) {
    const ok = await this.confirm.ask({
      title: `Supprimer le département ${d.code} ?`,
      message: d.nombreEnseignants > 0
        ? `${d.nombreEnseignants} enseignant(s) y sont rattachés : la suppression sera refusée tant qu’ils ne sont pas réaffectés.`
        : 'Cette action est irréversible.',
      confirmLabel: 'Supprimer',
      danger: true,
    });
    if (!ok) return;
    this.service.delete(d.id).subscribe({
      next: () => {
        this.departements.update(list => list.filter(x => x.id !== d.id));
        this.toast.success(`Département ${d.code} supprimé.`);
      },
      error: (err: ApiError) => this.toast.error(err.message),
    });
  }
}
