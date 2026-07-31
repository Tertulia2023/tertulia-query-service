# Build reproducibility

## Dependency

The `tertulia-query-service` depends on:

```text
br.org.tertulia:tertulia-kernel:1.0-SNAPSHOT
```

The build must not depend on this artifact having been installed previously in the developer's global Maven repository.

## Local validation

Use one isolated Maven repository for both projects:

```powershell
$Repo = 'C:\Projetos\_ENTREGAS_CHATGPT\m2-repro-query-service'

Remove-Item $Repo -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path $Repo -Force | Out-Null

Set-Location C:\Projetos\tertulia-kernel
mvn "-Dmaven.repo.local=$Repo" --batch-mode --no-transfer-progress clean install

Set-Location C:\Projetos\tertulia-query-service
mvn "-Dmaven.repo.local=$Repo" --batch-mode --no-transfer-progress clean test
```

## Continuous integration

The GitHub Actions workflow:

1. checks out the Query Service;
2. checks out the private Kernel with a read-only deploy key;
3. configures Java 21;
4. uses a temporary isolated Maven repository;
5. builds and installs the Kernel;
6. verifies dependency resolution;
7. runs the Query Service tests.

## Required secret

Create this Actions secret in `Tertulia2023/tertulia-query-service`:

```text
TERTULIA_KERNEL_DEPLOY_KEY
```

Its value must be the private key corresponding to a read-only deploy key registered in `Tertulia2023/tertulia-kernel`.

## Success criterion

The pull request must report this successful check:

```text
Query Service CI / Reproducible Maven build
```
