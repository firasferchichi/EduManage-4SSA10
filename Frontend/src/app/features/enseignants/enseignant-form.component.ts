import { ChangeDetectionStrategy, Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiError, Departement, EnseignantRequest, GRADES, Grade } from '../../core/models/enseignant.models';
import { EnseignantService } from '../../core/services/enseignant.service';
import { DepartementService } from '../../core/services/departement.service';
import { ToastService } from '../../core/services/toast.service';
import { IconComponent } from '../../shared/icon.component';

@Component({
  selector: 'app-enseignant-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, IconComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <a class="back-link" [routerLink]="isEdit() ? ['/enseignants', id()] : ['/enseignants']">
      <app-icon name="arrow-left" [size]="16" /> {{ isEdit() ? 'Retour à la fiche' : 'Retour à la liste' }}
    </a>

    <div class="page-header">
      <div>
        <h1>{{ isEdit() ? 'Modifier l’enseignant' : 'Nouvel enseignant' }}</h1>
        <p>{{ isEdit() ? 'Mettez à jour les informations puis enregistrez.' : 'Renseignez la fiche du nouvel enseignant.' }}</p>
      </div>
    </div>

    @if (serverError()) {
      <div class="alert error"><app-icon name="alert" /> <span>{{ serverError() }}</span></div>
    }

    @if (departements().length === 0 && !loading()) {
      <div class="alert info">
        <app-icon name="info" />
        <span>Aucun département n’existe encore. <a routerLink="/departements">Créez-en un</a> avant d’ajouter un enseignant.</span>
      </div>
    }

    <form class="card" [formGroup]="form" (ngSubmit)="submit()" novalidate>
      <div class="form-section">
        <div>
          <h3>Identité</h3>
          <p>Nom, prénom et coordonnées professionnelles.</p>
        </div>
        <div class="form-grid">
          <div class="field">
            <label for="prenom">Prénom<span class="req">*</span></label>
            <input id="prenom" class="input" formControlName="prenom" [class.invalid]="invalid('prenom')" placeholder="Doua" />
            @if (invalid('prenom')) { <span class="field-error">{{ errorOf('prenom') }}</span> }
          </div>
          <div class="field">
            <label for="nom">Nom<span class="req">*</span></label>
            <input id="nom" class="input" formControlName="nom" [class.invalid]="invalid('nom')" placeholder="Jlassi" />
            @if (invalid('nom')) { <span class="field-error">{{ errorOf('nom') }}</span> }
          </div>
          <div class="field">
            <label for="email">Email professionnel<span class="req">*</span></label>
            <input id="email" type="email" class="input" formControlName="email" [class.invalid]="invalid('email')" placeholder="prenom.nom@edumanage.tn" />
            @if (invalid('email')) { <span class="field-error">{{ errorOf('email') }}</span> }
          </div>
          <div class="field">
            <label for="telephone">Téléphone</label>
            <input id="telephone" class="input" formControlName="telephone" [class.invalid]="invalid('telephone')" placeholder="+216 20 123 456" />
            @if (invalid('telephone')) { <span class="field-error">{{ errorOf('telephone') }}</span> }
          </div>
        </div>
      </div>

      <div class="form-section">
        <div>
          <h3>Affectation</h3>
          <p>Matricule, département de rattachement et grade.</p>
        </div>
        <div class="form-grid">
          <div class="field">
            <label for="matricule">Matricule<span class="req">*</span></label>
            <input id="matricule" class="input mono" formControlName="matricule" [class.invalid]="invalid('matricule')" placeholder="ENS-001" />
            @if (invalid('matricule')) { <span class="field-error">{{ errorOf('matricule') }}</span> }
          </div>
          <div class="field">
            <label for="departementId">Département<span class="req">*</span></label>
            <select id="departementId" class="select" formControlName="departementId" [class.invalid]="invalid('departementId')">
              <option [ngValue]="null" disabled>Choisir un département</option>
              @for (d of departements(); track d.id) {
                <option [ngValue]="d.id">{{ d.code }} — {{ d.nom }}</option>
              }
            </select>
            @if (invalid('departementId')) { <span class="field-error">{{ errorOf('departementId') }}</span> }
          </div>
          <div class="field">
            <label for="grade">Grade<span class="req">*</span></label>
            <select id="grade" class="select" formControlName="grade" [class.invalid]="invalid('grade')">
              <option [ngValue]="null" disabled>Choisir un grade</option>
              @for (g of grades; track g.value) {
                <option [ngValue]="g.value">{{ g.label }}</option>
              }
            </select>
            @if (invalid('grade')) { <span class="field-error">{{ errorOf('grade') }}</span> }
          </div>
          <div class="field">
            <label for="specialite">Spécialité</label>
            <input id="specialite" class="input" formControlName="specialite" placeholder="Architecture logicielle" />
          </div>
        </div>
      </div>

      <div class="form-section">
        <div>
          <h3>Compte &amp; statut</h3>
          <p>Lien avec le compte Keycloak et activation.</p>
        </div>
        <div class="form-grid">
          <div class="field span-2">
            <label for="keycloakId">Identifiant Keycloak</label>
            <input id="keycloakId" class="input mono" formControlName="keycloakId" placeholder="Optionnel — claim « sub » du compte" />
            <span class="field-hint">Rempli automatiquement plus tard lors de l’intégration Keycloak.</span>
          </div>
          <div class="field span-2">
            <label class="switch">
              <input type="checkbox" formControlName="actif" />
              Enseignant actif
            </label>
            <span class="field-hint">Un enseignant inactif ne peut plus être affecté à de nouvelles séances.</span>
          </div>
        </div>
      </div>

      <div class="form-actions">
        <a class="btn btn-secondary" [routerLink]="isEdit() ? ['/enseignants', id()] : ['/enseignants']">Annuler</a>
        <button type="submit" class="btn btn-primary" [disabled]="saving()">
          @if (saving()) { <span class="spinner"></span> } @else { <app-icon name="check" [size]="16" /> }
          {{ isEdit() ? 'Enregistrer les modifications' : 'Créer l’enseignant' }}
        </button>
      </div>
    </form>
  `,
})
export class EnseignantFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private router = inject(Router);
  private enseignantService = inject(EnseignantService);
  private departementService = inject(DepartementService);
  private toast = inject(ToastService);

  /** Paramètre de route :id (absent en création). */
  id = input<string>();
  isEdit = computed(() => !!this.id());

  readonly grades = GRADES;
  departements = signal<Departement[]>([]);
  loading = signal(true);
  saving = signal(false);
  serverError = signal<string | null>(null);
  private serverFieldErrors = signal<Record<string, string>>({});

  form = this.fb.group({
    matricule: ['', [Validators.required, Validators.maxLength(30)]],
    nom: ['', [Validators.required, Validators.maxLength(60)]],
    prenom: ['', [Validators.required, Validators.maxLength(60)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    telephone: ['', [Validators.pattern(/^$|^[+0-9 ()-]{8,20}$/)]],
    grade: [null as Grade | null, Validators.required],
    specialite: [''],
    keycloakId: [''],
    actif: [true],
    departementId: [null as number | null, Validators.required],
  });

  ngOnInit() {
    this.departementService.getAll().subscribe({
      next: deps => {
        this.departements.set(deps);
        if (!this.isEdit()) this.loading.set(false);
      },
      error: (err: ApiError) => {
        this.serverError.set(err.message);
        this.loading.set(false);
      },
    });

    if (this.isEdit()) {
      this.enseignantService.getById(Number(this.id())).subscribe({
        next: e => {
          this.form.patchValue({
            matricule: e.matricule,
            nom: e.nom,
            prenom: e.prenom,
            email: e.email,
            telephone: e.telephone ?? '',
            grade: e.grade,
            specialite: e.specialite ?? '',
            keycloakId: e.keycloakId ?? '',
            actif: e.actif,
            departementId: e.departementId,
          });
          this.loading.set(false);
        },
        error: (err: ApiError) => {
          this.toast.error(err.message);
          this.router.navigate(['/enseignants']);
        },
      });
    }
  }

  invalid(name: string): boolean {
    const c = this.form.get(name);
    return !!c && ((c.invalid && (c.touched || c.dirty)) || !!this.serverFieldErrors()[name]);
  }

  errorOf(name: string): string {
    const server = this.serverFieldErrors()[name];
    if (server) return server;
    const e = this.form.get(name)?.errors ?? {};
    if (e['required']) return 'Ce champ est obligatoire.';
    if (e['email']) return 'Adresse email invalide.';
    if (e['maxlength']) return `${e['maxlength'].requiredLength} caractères maximum.`;
    if (e['pattern']) return 'Format invalide.';
    return '';
  }

  submit() {
    this.serverError.set(null);
    this.serverFieldErrors.set({});
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: EnseignantRequest = {
      matricule: v.matricule!,
      nom: v.nom!,
      prenom: v.prenom!,
      email: v.email!,
      telephone: v.telephone || null,
      grade: v.grade!,
      specialite: v.specialite || null,
      keycloakId: v.keycloakId || null,
      actif: !!v.actif,
      departementId: v.departementId!,
    };

    this.saving.set(true);
    const request$ = this.isEdit()
      ? this.enseignantService.update(Number(this.id()), body)
      : this.enseignantService.create(body);

    request$.subscribe({
      next: e => {
        this.saving.set(false);
        this.toast.success(this.isEdit() ? 'Modifications enregistrées.' : `${e.prenom} ${e.nom} a été ajouté(e).`);
        this.router.navigate(['/enseignants', e.id]);
      },
      error: (err: ApiError) => {
        this.saving.set(false);
        this.serverError.set(err.message);
        if (err.fieldErrors) this.serverFieldErrors.set(err.fieldErrors);
      },
    });
  }
}
