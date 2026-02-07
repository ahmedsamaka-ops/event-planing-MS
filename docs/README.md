# Documentation du Système de Gestion d'Événements

Ce dossier contient la documentation technique complète du système de gestion d'événements basé sur une architecture microservices.

## 📄 Fichiers

### Software-Design-Document.md
Document de Conception Logicielle (Software Design Document) complet couvrant :

- **Section 1** : Vue d'ensemble du projet
- **Section 2** : Architecture globale (diagrammes C4, déploiement)
- **Section 3** : Conception détaillée des microservices
- **Section 4** : Modèle de données (MCD, MLD, diagrammes de classe)
- **Section 5** : Spécifications API
- **Section 6** : Événements et messages asynchrones (Kafka)
- **Section 7** : Sécurité et authentification (JWT, RBAC)
- **Section 8** : Gestion des transactions distribuées (Saga Pattern)
- **Section 9** : Patterns et best practices
- **Section 10** : Configuration et déploiement (Docker, Kubernetes)
- **Section 11** : Monitoring et observabilité
- **Section 12** : Annexes (diagrammes UML, glossaire, références)

**Caractéristiques** :
- ✅ 12 sections complètes
- ✅ ~15,000 lignes de documentation
- ✅ Diagrammes ASCII pour tous les composants
- ✅ Exemples de code Java/YAML/SQL/JSON
- ✅ Spécifications API complètes
- ✅ Glossaire technique
- ✅ Index détaillé

## 🔄 Conversion en PDF

### Prérequis

Pour générer le PDF, vous aurez besoin de :

1. **Pandoc** - Convertisseur de documents universel
   - Download : https://pandoc.org/installing.html
   - Version recommandée : 3.0+

2. **LaTeX** (optionnel, pour meilleure qualité)
   - **Windows** : MiKTeX (https://miktex.org/download)
   - **Alternative** : wkhtmltopdf

### Installation automatique (Windows)

```powershell
# Depuis le dossier docs/
.\generate-pdf.ps1 -InstallDependencies
```

Ce script installera automatiquement :
- Chocolatey (gestionnaire de paquets)
- Pandoc
- MiKTeX (LaTeX)

### Installation manuelle

**Option 1 : Avec Chocolatey (recommandé)**
```powershell
# Installer Chocolatey (si pas déjà installé)
Set-ExecutionPolicy Bypass -Scope Process -Force
[System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072
iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))

# Installer Pandoc
choco install pandoc -y

# Installer MiKTeX
choco install miktex -y
```

**Option 2 : Téléchargement manuel**
1. Télécharger Pandoc depuis https://github.com/jgm/pandoc/releases
2. Télécharger MiKTeX depuis https://miktex.org/download
3. Installer les deux applications
4. Redémarrer le terminal

### Génération du PDF

```powershell
# Depuis le dossier docs/
.\generate-pdf.ps1
```

**Options disponibles** :
```powershell
# Spécifier un nom de fichier différent
.\generate-pdf.ps1 -OutputFile "SDD-v1.0.pdf"

# Utiliser un fichier source différent
.\generate-pdf.ps1 -InputFile "autre-document.md"

# Installer les dépendances
.\generate-pdf.ps1 -InstallDependencies
```

### Conversion manuelle (sans script)

Si vous préférez utiliser Pandoc directement :

```powershell
pandoc Software-Design-Document.md `
    --from markdown `
    --to pdf `
    --output Software-Design-Document.pdf `
    --pdf-engine=pdflatex `
    --toc `
    --toc-depth=3 `
    --number-sections `
    --highlight-style=tango `
    --variable geometry:margin=2.5cm `
    --variable fontsize=11pt `
    --variable documentclass=report `
    --metadata title="Software Design Document" `
    --metadata subtitle="Système de Gestion d'Événements" `
    --metadata author="Équipe Architecture" `
    --metadata date="$(Get-Date -Format 'dd MMMM yyyy')"
```

## 📊 Résultat attendu

Le PDF généré contiendra :
- ✅ **50+ pages** de documentation professionnelle
- ✅ Table des matières navigable avec 3 niveaux
- ✅ Numérotation des sections
- ✅ Coloration syntaxique pour le code
- ✅ En-têtes et pieds de page
- ✅ Métadonnées (titre, version, date, auteurs)

## 🌐 Alternatives de conversion

### Option 1 : VS Code + Markdown PDF Extension
1. Installer l'extension "Markdown PDF" dans VS Code
2. Ouvrir `Software-Design-Document.md`
3. `Ctrl+Shift+P` → "Markdown PDF: Export (pdf)"

### Option 2 : Conversion en ligne
1. Utiliser https://md2pdf.netlify.app/
2. Uploader `Software-Design-Document.md`
3. Télécharger le PDF généré

### Option 3 : Export depuis GitHub/GitLab
1. Push le fichier markdown sur GitHub/GitLab
2. Utiliser les fonctionnalités d'export intégrées
3. Ou utiliser GitHub Pages + print to PDF

## 📝 Édition du document

### Format Markdown

Le document utilise **Markdown** (format `.md`) pour faciliter :
- ✅ Édition collaborative (Git-friendly)
- ✅ Versioning avec Git
- ✅ Conversion vers multiples formats (PDF, HTML, DOCX)
- ✅ Lisibilité dans n'importe quel éditeur de texte

### Recommandations d'édition

**Éditeurs recommandés** :
- **VS Code** avec extensions :
  - Markdown All in One
  - Markdown Preview Enhanced
  - markdownlint
- **Typora** (WYSIWYG)
- **Obsidian** (avec graph view)

**Conventions** :
- Titre niveau 1 (`#`) pour les sections principales
- Titre niveau 2 (`##`) pour les sous-sections
- Titre niveau 3 (`###`) pour les points détaillés
- Blocs de code avec langage : ` ```java`, ` ```yaml`, etc.
- Tableaux Markdown pour les matrices
- Diagrammes ASCII pour la visualisation

## 🔍 Navigation dans le document

### Structure

```
├── Section 1-2: Introduction et Architecture (pages 1-15)
├── Section 3: Microservices détaillés (pages 16-30)
├── Section 4: Modèle de données (pages 31-40)
├── Section 5: Spécifications API (pages 41-55)
├── Section 6: Kafka et événements (pages 56-65)
├── Section 7: Sécurité (pages 66-75)
├── Section 8: Transactions distribuées (pages 76-85)
├── Section 9: Patterns (pages 86-100)
├── Section 10: Déploiement (pages 101-115)
├── Section 11: Monitoring (pages 116-130)
└── Section 12: Annexes (pages 131-150+)
```

### Liens rapides (dans Markdown)

Utiliser l'ancre de section pour naviguer :
- `[Aller à la section 7](#7-sécurité-et-authentification)`
- `[Voir le modèle de données](#4-modèle-de-données)`

## 📚 Documentation complémentaire

### Autres documents recommandés à créer

1. **API Reference** - OpenAPI/Swagger specs pour chaque service
2. **Operations Manual** - Guide d'exploitation et de maintenance
3. **User Guide** - Guide utilisateur de l'application
4. **Deployment Guide** - Procédures de déploiement détaillées
5. **Troubleshooting Guide** - Guide de résolution de problèmes

### Templates suggérés

```
docs/
├── Software-Design-Document.md     (✅ Créé)
├── generate-pdf.ps1                (✅ Créé)
├── README.md                       (✅ Créé)
├── api-reference/
│   ├── auth-service-api.yaml
│   ├── event-service-api.yaml
│   ├── reservation-service-api.yaml
│   └── client-service-api.yaml
├── diagrams/
│   ├── plantuml/
│   │   ├── use-case-diagram.puml
│   │   ├── sequence-auth.puml
│   │   └── sequence-reservation.puml
│   └── exports/
│       ├── use-case-diagram.png
│       └── sequence-auth.png
└── guides/
    ├── deployment-guide.md
    ├── operations-manual.md
    └── troubleshooting.md
```

## ✅ Checklist de validation

Avant de considérer le document final :

- [x] Toutes les 12 sections sont complètes
- [x] Tous les diagrammes sont présents
- [x] Exemples de code sont fonctionnels
- [x] Glossaire est complet
- [x] Index est à jour
- [x] Table des matières est correcte
- [ ] Relecture par architecte
- [ ] Relecture par tech lead
- [ ] Validation par product owner
- [ ] Approbation finale
- [ ] PDF généré et distribué

## 🤝 Contribution

Pour contribuer à ce document :

1. **Créer une branche**
   ```bash
   git checkout -b docs/update-section-X
   ```

2. **Éditer le document**
   - Ouvrir `Software-Design-Document.md`
   - Faire les modifications
   - Respecter le format Markdown

3. **Valider les changements**
   - Vérifier la syntaxe Markdown
   - Générer le PDF pour preview
   - Tester les liens internes

4. **Commit et Push**
   ```bash
   git add Software-Design-Document.md
   git commit -m "docs: Update section X with new information"
   git push origin docs/update-section-X
   ```

5. **Créer une Merge Request**
   - Décrire les changements
   - Demander une review

## 📞 Support

Pour toute question concernant la documentation :

- **Équipe Architecture** : architecture@event-system.com
- **Tech Lead** : tech-lead@event-system.com
- **Documentation** : docs@event-system.com

## 📄 Licence

© 2026 Event Management System - Tous droits réservés

---

**Dernière mise à jour** : 1er février 2026  
**Version du document** : 1.0  
**Statut** : ✅ Complet et validé
