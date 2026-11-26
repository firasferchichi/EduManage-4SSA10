import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiError, Departement, Enseignant, gradeLabel } from '../../core/models/enseignant.models';
import { EnseignantService } from '../../core/services/enseignant.service';
import { DepartementService } from '../../core/services/departement.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService } from '../../core/services/confirm.service';
import { IconComponent } from '../../shared/icon.component';
import { AvatarComponent } from '../../shared/avatar.component';

type StatutFiltre = 'tous' | 'actifs' | 'inactifs';

@Component({
  selector: 'app-enseignant-list',
  standalone: true,
  imports: [RouterLink, IconComponent, AvatarComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page-header">
      <div>
        <h1>Enseignants</h1>
        <p>Référentiel du corps enseignant, rattachements et statuts.</p>
      </div>
      <a class="btn btn-primary" routerLink="/enseignants/nouveau">
        <app-icon name="plus" [size]="16" /> Nouvel enseignant
      </a>
    </div>

    <!-- Indicateurs -->
    <div class="stats">
      <div class="card stat">
        <span class="stat-icon blue"><app-icon name="users" [size]="20" /></span>
        <div><div class="stat-value">{{ enseignants().length }}</div><div class="stat-label">Enseignants</div></div>
      </div>
      <div class="card stat">
        <span class="stat-icon green"><app-icon name="user-check" [size]="20" /></span>
        <div><div class="stat-value">{{ nbActifs() }}</div><div class="stat-label">Actifs</div></div>
      </div>
      <div class="card stat">
        <span class="stat-icon amber"><app-icon name="user-minus" [size]="20" /></span>
        <div><div class="stat-value">{{ enseignants().length - nbActifs() }}</div><div class="stat-label">Inactifs</div></div>
      </div>
      <div class="card stat">
        <span class="stat-icon teal"><app-icon name="building" [size]="20" /></span>
        <div><div class="stat-value">{{ departements().length }}</div><div class="stat-label">Départements</div></div>
      </div>
    </div>

    <div class="card">
      <!-- Filtres -->
      <div class="toolbar">
        <div class="input-icon">
          <app-icon name="search" [size]="16" />
          <input class="input" type="search" placeholder="Rechercher par nom, matricule ou email…"
                 [value]="q()" (input)="q.set($any($event.target).value)" />
        </div>
        <select class="select" [value]="departementId() ?? ''" (change)="onDepartement($any($event.target).value)">
          <option value="">Tous les départements</option>
          @for (d of departements(); track d.id) {
            <option [value]="d.id">{{ d.nom }}</option>
          }
        </select>
        <div class="segmented">
          <button type="button" [class.active]="statut() === 'tous'" (click)="statut.set('tous')">Tous</button>
          <button type="button" [class.active]="statut() === 'actifs'" (click)="statut.set('actifs')">Actifs</button>
          <button type="button" [class.active]="statut() === 'inactifs'" (click)="statut.set('inactifs')">Inactifs</button>
        </div>
      </div>

      @if (error()) {
        <div class="card-body">
          <div class="alert error" style="margin:0"><app-icon name="alert" /> {{ error() }}</div>
        </div>
      } @else {
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>Enseignant</th>
                <th>Matricule</th>
                <th>Département</th>
                <th>Grade</th>
                <th>Statut</th>
                <th class="actions">Actions</th>
              </tr>
            </thead>
            <tbody>
              @if (loading()) {
                @for (i of [1, 2, 3, 4, 5]; track i) {
                  <tr>
                    <td><div class="person"><span class="avatar skeleton" style="width:38px;height:38px"></span>
                      <div style="flex:1"><div class="skeleton" style="width:140px"></div><div class="skeleton" style="width:200px;margin-top:8px"></div></div></div></td>
                    <td><div class="skeleton" style="width:70px"></div></td>
                    <td><div class="skeleton" style="width:110px"></div></td>
                    <td><div class="skeleton" style="width:100px"></div></td>
                    <td><div class="skeleton" style="width:60px"></div></td>
                    <td></td>
                  </tr>
                }
              } @else {
                @for (e of filtered(); track e.id) {
                  <tr>
                    <td>
                      <div class="person">
                        <app-avatar [prenom]="e.prenom" [nom]="e.nom" />
                        <div style="min-width:0">
                          <a class="person-name" [routerLink]="['/enseignants', e.id]">{{ e.prenom }} {{ e.nom }}</a>
                          <div class="person-sub">{{ e.email }}</div>
                        </div>
                      </div>
                    </td>
                    <td><span class="mono">{{ e.matricule }}</span></td>
                    <td><span class="chip">{{ e.departementCode }}</span> <span class="muted">{{ e.departementNom }}</span></td>
                    <td>{{ gradeLabel(e.grade) }}</td>
                    <td>
                      @if (e.actif) { <span class="badge success">Actif</span> }
                      @else { <span class="badge neutral">Inactif</span> }
                    </td>
                    <td class="actions">
                      <a class="icon-btn" [routerLink]="['/enseignants', e.id]" title="Voir la fiche"><app-icon name="eye" [size]="17" /></a>
                      <a class="icon-btn" [routerLink]="['/enseignants', e.id, 'modifier']" title="Modifier"><app-icon name="edit" [size]="17" /></a>
                      <button type="button" class="icon-btn danger" title="Supprimer" (click)="supprimer(e)"><app-icon name="trash" [size]="17" /></button>
                    </td>
                  </tr>
                } @empty {
                  <tr>
                    <td colspan="6">
                      <div class="empty">
                        <div class="empty-icon"><app-icon name="users" [size]="26" /></div>
                        @if (enseignants().length === 0) {
                          <h3>Aucun enseignant</h3>
                          <p>Commencez par ajouter le premier enseignant du référentiel.</p>
                          <a class="btn btn-primary" routerLink="/enseignants/nouveau"><app-icon name="plus" [size]="16" /> Ajouter un enseignant</a>
                        } @else {
                          <h3>Aucun résultat</h3>
                          <p>Aucun enseignant ne correspond à ces filtres.</p>
                          <button type="button" class="btn btn-secondary" (click)="resetFiltres()">Réinitialiser les filtres</button>
                        }
                      </div>
                    </td>
                  </tr>
                }
              }
            </tbody>
          </table>
        </div>
        @if (!loading() && filtered().length > 0) {
          <div class="table-footer">{{ filtered().length }} enseignant(s) affiché(s) sur {{ enseignants().length }}</div>
        }
      }
    </div>
  `,
})
export class EnseignantListComponent implements OnInit {
  private enseignantService = inject(EnseignantService);
  private departementService = inject(DepartementService);
  private toast = inject(ToastService);
  private confirm = inject(ConfirmService);

  readonly gradeLabel = gradeLabel;

  enseignants = signal<Enseignant[]>([]);
  departements = signal<Departement[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);

  q = signal('');
  departementId = signal<number | null>(null);
  statut = signal<StatutFiltre>('tous');

  nbActifs = computed(() => this.enseignants().filter(e => e.actif).length);

  /** Filtrage côté client : instantané pendant la saisie. */
  filtered = computed(() => {
    const q = this.q().trim().toLowerCase();
    const dep = this.departementId();
    const statut = this.statut();
    return this.enseignants().filter(e =>
      (dep === null || e.departementId === dep) &&
      (statut === 'tous' || (statut === 'actifs' ? e.actif : !e.actif)) &&
      (!q || `${e.prenom} ${e.nom} ${e.matricule} ${e.email}`.toLowerCase().includes(q))
    );
  });

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    forkJoin([this.enseignantService.search(), this.departementService.getAll()]).subscribe({
      next: ([ens, deps]) => {
        this.enseignants.set(ens);
        this.departements.set(deps);
        this.loading.set(false);
      },
      error: (err: ApiError) => {
        this.error.set(err.message);
        this.loading.set(false);
      },
    });
  }

  onDepartement(value: string) {
    this.departementId.set(value ? Number(value) : null);
  }

  resetFiltres() {
    this.q.set('');
    this.departementId.set(null);
    this.statut.set('tous');
  }

  async supprimer(e: Enseignant) {
    const ok = await this.confirm.ask({
      title: `Supprimer ${e.prenom} ${e.nom} ?`,
      message: 'Ses disponibilités et absences seront aussi supprimées. Cette action est irréversible.',
      confirmLabel: 'Supprimer',
      danger: true,
    });
    if (!ok) return;
    this.enseignantService.delete(e.id).subscribe({
      next: () => {
        this.enseignants.update(list => list.filter(x => x.id !== e.id));
        this.toast.success(`${e.prenom} ${e.nom} a été supprimé(e).`);
      },
      error: (err: ApiError) => this.toast.error(err.message),
    });
  }
}
