import { ChangeDetectionStrategy, Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import {
  Absence, ApiError, Disponibilite, Enseignant, JOURS, Jour, gradeLabel
} from '../../core/models/enseignant.models';
import { EnseignantService } from '../../core/services/enseignant.service';
import { ToastService } from '../../core/services/toast.service';
import { ConfirmService } from '../../core/services/confirm.service';
import { IconComponent } from '../../shared/icon.component';
import { AvatarComponent } from '../../shared/avatar.component';

type Onglet = 'disponibilites' | 'absences';

const MOIS = ['Jan', 'Fév', 'Mar', 'Avr', 'Mai', 'Juin', 'Juil', 'Août', 'Sep', 'Oct', 'Nov', 'Déc'];

@Component({
  selector: 'app-enseignant-detail',
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule, DatePipe, IconComponent, AvatarComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <a class="back-link" routerLink="/enseignants"><app-icon name="arrow-left" [size]="16" /> Retour à la liste</a>

    @if (loading()) {
      <div class="card" style="padding:28px">
        <div class="skeleton" style="width:240px;height:22px"></div>
        <div class="skeleton" style="width:360px;margin-top:14px"></div>
        <div class="skeleton" style="width:100%;height:160px;margin-top:28px"></div>
      </div>
    }

    @if (!loading() && enseignant(); as e) {

      <!-- ===================== En-tête profil ===================== -->
      <div class="card" style="margin-bottom:20px">
        <div class="profile-cover"></div>
        <div class="profile-head">
          <app-avatar [prenom]="e.prenom" [nom]="e.nom" size="xl" />
          <div class="identity">
            <h1>
              {{ e.prenom }} {{ e.nom }}
              @if (e.actif) { <span class="badge success">Actif</span> } @else { <span class="badge neutral">Inactif</span> }
            </h1>
            <div class="meta">
              <span class="mono">{{ e.matricule }}</span>
              <span class="subtle">•</span>
              <span class="chip">{{ e.departementCode }}</span> {{ e.departementNom }}
              <span class="subtle">•</span>
              {{ gradeLabel(e.grade) }}
            </div>
          </div>
          <div class="profile-actions">
            <button type="button" class="btn btn-secondary" (click)="toggleStatut(e)">
              <app-icon name="power" [size]="16" /> {{ e.actif ? 'Désactiver' : 'Activer' }}
            </button>
            <a class="btn btn-secondary" [routerLink]="['/enseignants', e.id, 'modifier']"><app-icon name="edit" [size]="16" /> Modifier</a>
            <button type="button" class="btn btn-danger-soft" (click)="supprimer(e)"><app-icon name="trash" [size]="16" /> Supprimer</button>
          </div>
        </div>
        <div class="info-grid">
          <div class="info-item"><div class="k"><app-icon name="mail" [size]="13" /> Email</div><div class="v" [title]="e.email">{{ e.email }}</div></div>
          <div class="info-item"><div class="k"><app-icon name="phone" [size]="13" /> Téléphone</div><div class="v">{{ e.telephone || '—' }}</div></div>
          <div class="info-item"><div class="k"><app-icon name="briefcase" [size]="13" /> Spécialité</div><div class="v">{{ e.specialite || '—' }}</div></div>
          <div class="info-item"><div class="k"><app-icon name="calendar" [size]="13" /> Membre depuis</div><div class="v">{{ e.dateCreation | date: 'd MMMM y' }}</div></div>
        </div>
      </div>

      <!-- ===================== Onglets ===================== -->
      <div class="card">
        <div class="tabs">
          <button type="button" class="tab" [class.active]="onglet() === 'disponibilites'" (click)="onglet.set('disponibilites')">
            <app-icon name="clock" [size]="16" /> Disponibilités <span class="count">{{ plages().length }}</span>
          </button>
          <button type="button" class="tab" [class.active]="onglet() === 'absences'" (click)="onglet.set('absences')">
            <app-icon name="calendar" [size]="16" /> Absences <span class="count">{{ absences().length }}</span>
          </button>
        </div>

        @if (onglet() === 'disponibilites') {
          <!-- ---------- Disponibilités ---------- -->
          <div class="card-body">
            <div class="page-header" style="margin-bottom:16px;align-items:center">
              <div>
                <h3 style="font-size:15px">Semaine type</h3>
                <p style="font-size:13px">{{ totalHeures() }} de disponibilité par semaine · utilisées par le service cours pour planifier les séances.</p>
              </div>
              <div style="display:flex;gap:8px">
                @if (dirty()) {
                  <button type="button" class="btn btn-ghost" (click)="annulerPlages()">Annuler</button>
                }
                <button type="button" class="btn btn-primary" [disabled]="!dirty() || savingPlages()" (click)="enregistrerPlages()">
                  @if (savingPlages()) { <span class="spinner"></span> } @else { <app-icon name="save" [size]="16" /> }
                  Enregistrer
                </button>
              </div>
            </div>

            <form class="slot-form" [formGroup]="slotForm" (ngSubmit)="ajouterPlage()">
              <div class="field">
                <label>Jour</label>
                <select class="select" formControlName="jour">
                  @for (j of jours; track j.value) { <option [ngValue]="j.value">{{ j.label }}</option> }
                </select>
              </div>
              <div class="field">
                <label>Début</label>
                <input class="input" type="time" formControlName="heureDebut" />
              </div>
              <div class="field">
                <label>Fin</label>
                <input class="input" type="time" formControlName="heureFin" />
              </div>
              <button type="submit" class="btn btn-secondary"><app-icon name="plus" [size]="16" /> Ajouter</button>
            </form>
            @if (slotError()) {
              <div class="alert error"><app-icon name="alert" /> {{ slotError() }}</div>
            }

            <div class="week">
              @for (j of jours; track j.value) {
                <div class="day">
                  <div class="day-head">{{ j.label }} <small>{{ parJour()[j.value].length }}</small></div>
                  <div class="day-body">
                    @for (p of parJour()[j.value]; track $index) {
                      <div class="slot">
                        {{ p.heureDebut }} – {{ p.heureFin }}
                        <button type="button" title="Retirer" (click)="retirerPlage(p)"><app-icon name="x" [size]="14" /></button>
                      </div>
                    } @empty {
                      <div class="day-empty">Indisponible</div>
                    }
                  </div>
                </div>
              }
            </div>
          </div>
        } @else {
          <!-- ---------- Absences ---------- -->
          <div class="card-body">
            <div class="split">
              <form class="card" style="box-shadow:none" [formGroup]="absenceForm" (ngSubmit)="declarerAbsence()">
                <div class="card-header"><h3>Déclarer une absence</h3></div>
                <div class="card-body" style="display:flex;flex-direction:column;gap:14px">
                  <div class="form-grid">
                    <div class="field">
                      <label>Du<span class="req">*</span></label>
                      <input class="input" type="date" formControlName="dateDebut" />
                    </div>
                    <div class="field">
                      <label>Au<span class="req">*</span></label>
                      <input class="input" type="date" formControlName="dateFin" />
                    </div>
                  </div>
                  <div class="field">
                    <label>Motif<span class="req">*</span></label>
                    <textarea class="textarea" formControlName="motif" placeholder="Congé maladie, conférence, mission…"></textarea>
                  </div>
                  <label class="checkbox"><input type="checkbox" formControlName="justifiee" /> Absence justifiée</label>
                  @if (absenceError()) {
                    <div class="alert error" style="margin:0"><app-icon name="alert" /> {{ absenceError() }}</div>
                  }
                  <button type="submit" class="btn btn-primary" [disabled]="absenceForm.invalid || savingAbsence()">
                    @if (savingAbsence()) { <span class="spinner"></span> } @else { <app-icon name="plus" [size]="16" /> }
                    Déclarer l’absence
                  </button>
                  <span class="field-hint">Les étudiants concernés seront prévenus et les séances marquées à replanifier (événement enseignant.absent).</span>
                </div>
              </form>

              <div class="card" style="box-shadow:none">
                <div class="card-header">
                  <h3>Historique</h3>
                  <span class="subtle">{{ totalJoursAbsence() }} jour(s) au total</span>
                </div>
                @if (absences().length === 0) {
                  <div class="empty">
                    <div class="empty-icon"><app-icon name="calendar" [size]="26" /></div>
                    <h3>Aucune absence</h3>
                    <p>Aucune absence n’a été déclarée pour cet enseignant.</p>
                  </div>
                } @else {
                  <div class="table-wrap">
                    <table class="table">
                      <thead><tr><th>Période</th><th>Motif</th><th>Statut</th><th class="actions"></th></tr></thead>
                      <tbody>
                        @for (a of absences(); track a.id) {
                          <tr>
                            <td>
                              <div class="period">
                                <div class="date-box"><div class="m">{{ mois(a.dateDebut) }}</div><div class="d">{{ jourDuMois(a.dateDebut) }}</div></div>
                                <div>
                                  <div style="font-weight:600">{{ a.dateDebut | date: 'dd/MM/y' }} → {{ a.dateFin | date: 'dd/MM/y' }}</div>
                                  <div class="subtle" style="font-size:12.5px">{{ a.nombreJours }} jour(s)</div>
                                </div>
                              </div>
                            </td>
                            <td style="max-width:260px">{{ a.motif }}</td>
                            <td>
                              <button type="button" class="badge" style="border:0;cursor:pointer"
                                      [class.success]="a.justifiee" [class.warning]="!a.justifiee"
                                      title="Cliquer pour changer" (click)="toggleJustification(a)">
                                {{ a.justifiee ? 'Justifiée' : 'Non justifiée' }}
                              </button>
                            </td>
                            <td class="actions">
                              <button type="button" class="icon-btn danger" title="Supprimer" (click)="supprimerAbsence(a)"><app-icon name="trash" [size]="17" /></button>
                            </td>
                          </tr>
                        }
                      </tbody>
                    </table>
                  </div>
                }
              </div>
            </div>
          </div>
        }
      </div>
    }
  `,
})
export class EnseignantDetailComponent implements OnInit {
  private fb = inject(FormBuilder);
  private router = inject(Router);
  private service = inject(EnseignantService);
  private toast = inject(ToastService);
  private confirm = inject(ConfirmService);

  id = input.required<string>();

  readonly jours = JOURS;
  readonly gradeLabel = gradeLabel;

  enseignant = signal<Enseignant | null>(null);
  loading = signal(true);
  onglet = signal<Onglet>('disponibilites');

  // ---------- Disponibilités ----------
  private plagesServeur = signal<Disponibilite[]>([]);
  plages = signal<Disponibilite[]>([]);
  savingPlages = signal(false);
  slotError = signal<string | null>(null);
  dirty = computed(() => JSON.stringify(this.plages()) !== JSON.stringify(this.plagesServeur()));

  parJour = computed(() => {
    const map = {} as Record<Jour, Disponibilite[]>;
    for (const j of JOURS) map[j.value] = [];
    map['SUNDAY'] = [];
    for (const p of this.plages()) map[p.jour].push(p);
    for (const k of Object.keys(map) as Jour[]) map[k].sort((a, b) => a.heureDebut.localeCompare(b.heureDebut));
    return map;
  });

  totalHeures = computed(() => {
    const min = this.plages().reduce((acc, p) => acc + this.toMin(p.heureFin) - this.toMin(p.heureDebut), 0);
    const h = Math.floor(min / 60), m = min % 60;
    return m ? `${h} h ${m.toString().padStart(2, '0')}` : `${h} h`;
  });

  slotForm = this.fb.nonNullable.group({
    jour: ['MONDAY' as Jour, Validators.required],
    heureDebut: ['08:30', Validators.required],
    heureFin: ['12:00', Validators.required],
  });

  // ---------- Absences ----------
  absences = signal<Absence[]>([]);
  savingAbsence = signal(false);
  absenceError = signal<string | null>(null);
  totalJoursAbsence = computed(() => this.absences().reduce((acc, a) => acc + a.nombreJours, 0));

  absenceForm = this.fb.nonNullable.group({
    dateDebut: ['', Validators.required],
    dateFin: ['', Validators.required],
    motif: ['', [Validators.required, Validators.maxLength(255)]],
    justifiee: [false],
  });

  ngOnInit() {
    const id = Number(this.id());
    forkJoin([this.service.getById(id), this.service.getDisponibilites(id), this.service.getAbsences(id)]).subscribe({
      next: ([e, dispos, abs]) => {
        this.enseignant.set(e);
        this.setPlagesServeur(dispos);
        this.absences.set(abs);
        this.loading.set(false);
      },
      error: (err: ApiError) => {
        this.toast.error(err.message);
        this.router.navigate(['/enseignants']);
      },
    });
  }

  // ===================== Profil =====================

  toggleStatut(e: Enseignant) {
    this.service.changerStatut(e.id, !e.actif).subscribe({
      next: updated => {
        this.enseignant.set(updated);
        this.toast.success(updated.actif ? 'Enseignant activé.' : 'Enseignant désactivé.');
      },
      error: (err: ApiError) => this.toast.error(err.message),
    });
  }

  async supprimer(e: Enseignant) {
    const ok = await this.confirm.ask({
      title: `Supprimer ${e.prenom} ${e.nom} ?`,
      message: 'Ses disponibilités et absences seront aussi supprimées. Cette action est irréversible.',
      confirmLabel: 'Supprimer',
      danger: true,
    });
    if (!ok) return;
    this.service.delete(e.id).subscribe({
      next: () => {
        this.toast.success(`${e.prenom} ${e.nom} a été supprimé(e).`);
        this.router.navigate(['/enseignants']);
      },
      error: (err: ApiError) => this.toast.error(err.message),
    });
  }

  // ===================== Disponibilités =====================

  ajouterPlage() {
    this.slotError.set(null);
    const { jour, heureDebut, heureFin } = this.slotForm.getRawValue();
    if (!heureDebut || !heureFin || heureFin <= heureDebut) {
      this.slotError.set('L’heure de fin doit être après l’heure de début.');
      return;
    }
    const conflit = this.plages().find(p => p.jour === jour && heureDebut < p.heureFin && p.heureDebut < heureFin);
    if (conflit) {
      this.slotError.set(`Chevauchement avec la plage ${conflit.heureDebut} – ${conflit.heureFin}.`);
      return;
    }
    this.plages.update(list => [...list, { jour, heureDebut, heureFin }]);
  }

  retirerPlage(p: Disponibilite) {
    this.plages.update(list => list.filter(x => x !== p));
  }

  annulerPlages() {
    this.plages.set([...this.plagesServeur()]);
    this.slotError.set(null);
  }

  enregistrerPlages() {
    const e = this.enseignant();
    if (!e) return;
    this.savingPlages.set(true);
    this.service.saveDisponibilites(e.id, this.plages()).subscribe({
      next: saved => {
        this.setPlagesServeur(saved);
        this.savingPlages.set(false);
        this.toast.success('Disponibilités enregistrées.');
      },
      error: (err: ApiError) => {
        this.savingPlages.set(false);
        this.toast.error(err.message);
      },
    });
  }

  private setPlagesServeur(list: Disponibilite[]) {
    // On ne garde que les champs comparés par dirty()
    const clean = list.map(({ jour, heureDebut, heureFin }) => ({ jour, heureDebut, heureFin }));
    this.plagesServeur.set(clean);
    this.plages.set([...clean]);
  }

  private toMin(hhmm: string): number {
    const [h, m] = hhmm.split(':').map(Number);
    return h * 60 + m;
  }

  // ===================== Absences =====================

  declarerAbsence() {
    const e = this.enseignant();
    if (!e || this.absenceForm.invalid) return;
    this.absenceError.set(null);
    const v = this.absenceForm.getRawValue();
    if (v.dateFin < v.dateDebut) {
      this.absenceError.set('La date de fin doit être postérieure ou égale à la date de début.');
      return;
    }
    this.savingAbsence.set(true);
    this.service.declarerAbsence(e.id, v).subscribe({
      next: a => {
        this.absences.update(list => [a, ...list].sort((x, y) => y.dateDebut.localeCompare(x.dateDebut)));
        this.absenceForm.reset();
        this.savingAbsence.set(false);
        this.toast.success('Absence déclarée.');
      },
      error: (err: ApiError) => {
        this.savingAbsence.set(false);
        this.absenceError.set(err.message);
      },
    });
  }

  toggleJustification(a: Absence) {
    this.service.justifierAbsence(a.enseignantId, a.id, !a.justifiee).subscribe({
      next: updated => this.absences.update(list => list.map(x => (x.id === updated.id ? updated : x))),
      error: (err: ApiError) => this.toast.error(err.message),
    });
  }

  async supprimerAbsence(a: Absence) {
    const ok = await this.confirm.ask({
      title: 'Supprimer cette absence ?',
      message: `Absence du ${a.dateDebut} au ${a.dateFin} (${a.motif}).`,
      confirmLabel: 'Supprimer',
      danger: true,
    });
    if (!ok) return;
    this.service.deleteAbsence(a.enseignantId, a.id).subscribe({
      next: () => {
        this.absences.update(list => list.filter(x => x.id !== a.id));
        this.toast.success('Absence supprimée.');
      },
      error: (err: ApiError) => this.toast.error(err.message),
    });
  }

  mois(iso: string): string {
    return MOIS[Number(iso.slice(5, 7)) - 1] ?? '';
  }

  jourDuMois(iso: string): string {
    return iso.slice(8, 10);
  }
}
