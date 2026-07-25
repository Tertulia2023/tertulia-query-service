# TERTÚLIA Query Service Contract

**Versão:** 0.1
**Status:** Draft Normativo
**Issue de origem:** #1 — Implement first SIT Query Service
**Referência de roadmap:** SIT TERTÚLIA #71

---

## 1. Finalidade

Este documento define o contrato mínimo do TERTÚLIA Query Service.

O contrato estabelece:

- como uma consulta estruturada entra no serviço;
- quais intenções mínimas são reconhecidas;
- como o contexto da consulta é representado;
- como evidências, fontes, confiança e rastreabilidade são projetadas para fora do Kernel;
- como uma resposta estruturada é produzida.

Este contrato não define interface de usuário, linguagem natural, protocolo HTTP, banco de dados ou mecanismo de inteligência artificial.

---

## 2. Fronteira

O fluxo é:

    QueryRequest
         ↓
    Query Service
         ↓
    TERTÚLIA Kernel
         ↓
    QueryResponse

O Query Service depende do Kernel.

O Kernel não depende do Query Service.

Objetos internos do Kernel não constituem automaticamente o contrato público do Query Service.

---

## 3. QueryRequest

`QueryRequest` representa uma consulta já estruturada.

Campos mínimos:

    id
    subject
    intent
    context

### 3.1. id

Identificador da consulta.

Deve ser:

- não nulo;
- não vazio;
- estável durante todo o processamento da consulta.

A resposta deverá preservar esse identificador.

### 3.2. subject

Referência ao objeto principal procurado.

Exemplo:

    capacitacao-agricultores

O `subject` não precisa conter um `KnowledgeNode`.

Cabe ao Query Service resolver a referência externa para o conhecimento correspondente no Kernel.

### 3.3. intent

Tipo de informação procurada.

Será representado por `QueryIntent`.

### 3.4. context

Informação adicional usada para delimitar ou desambiguar o subject.

Será representada por `QueryContext`.

O contexto poderá ser ausente quando a referência do subject for suficiente para uma resolução inequívoca.

---

## 4. QueryIntent

`QueryIntent` representa a finalidade estruturada da consulta.

A primeira versão deverá considerar:

    VERIFY_OCCURRENCE
    FIND_EVIDENCE
    IDENTIFY_SOURCE
    RECONSTRUCT_PROCESS
    FIND_DECISION
    READ_INDICATOR
    EVALUATE_CONFIDENCE

### 4.1. VERIFY_OCCURRENCE

Verifica se existe conhecimento estruturado que sustente a ocorrência de determinado fato ou atividade.

### 4.2. FIND_EVIDENCE

Localiza evidências relacionadas ao subject.

### 4.3. IDENTIFY_SOURCE

Identifica fontes relacionadas ao conhecimento consultado.

### 4.4. RECONSTRUCT_PROCESS

Solicita reconstrução do processo de conhecimento relacionado ao subject.

### 4.5. FIND_DECISION

Localiza decisões relacionadas ao contexto consultado.

### 4.6. READ_INDICATOR

Consulta indicadores relacionados ao contexto.

### 4.7. EVALUATE_CONFIDENCE

Obtém avaliação epistêmica aplicável ao conhecimento consultado.

A existência desses intents não obriga a primeira implementação a executar todos eles.

A primeira prova executável deverá implementar somente o menor subconjunto necessário para validar a arquitetura.

---

## 5. QueryContext

`QueryContext` representa informações auxiliares da consulta.

A primeira versão deverá admitir:

    processReference
    domainReference

Os campos poderão ser opcionais.

Exemplo:

    processReference = acao-210v
    domainReference  = desenvolvimento-rural/acao-210v

O QueryContext não poderá conter regras específicas da Ação 210V.

Os valores acima são apenas dados do cenário de validação.

---

## 6. QueryResponse

`QueryResponse` representa o resultado estruturado da consulta.

Campos mínimos:

    requestId
    answer
    evidences
    sources
    confidence
    trace
    limitations
    unresolvedContradictions

### 6.1. requestId

Deve corresponder ao `id` da QueryRequest que originou a resposta.

### 6.2. answer

Resultado principal da consulta.

O `answer` deverá expressar somente conhecimento que possa ser derivado dos dados consultados.

Ele não constitui texto editorial ou apresentação final ao usuário.

### 6.3. evidences

Coleção de `AnswerEvidence`.

Pode ser vazia.

### 6.4. sources

Coleção de `AnswerSource`.

Pode ser vazia.

### 6.5. confidence

Representação `AnswerConfidence`.

Pode indicar ausência de avaliação epistêmica.

### 6.6. trace

Representação `AnswerTrace`.

Deve permitir compreender de onde a resposta foi reconstruída.

### 6.7. limitations

Limitações conhecidas associadas à avaliação.

Pode ser uma coleção vazia.

### 6.8. unresolvedContradictions

Contradições ainda não resolvidas.

Pode ser uma coleção vazia.

---

## 7. AnswerEvidence

`AnswerEvidence` é a projeção externa de uma `KnowledgeEvidence`.

Campos mínimos:

    reference
    title
    description
    type

### 7.1. reference

Identificador que permite rastrear a projeção até a evidência original.

### 7.2. title

Título derivado da evidência existente.

### 7.3. description

Descrição derivada da evidência existente.

### 7.4. type

Tipo derivado de `EvidenceType`.

O Query Service não poderá alterar o significado do tipo original.

---

## 8. AnswerSource

`AnswerSource` é a projeção externa de uma `KnowledgeSource`.

Campos mínimos:

    reference
    title
    origin
    type

A informação deverá ser derivada da fonte existente no Kernel.

O Query Service não poderá atribuir uma fonte inexistente.

---

## 9. AnswerConfidence

`AnswerConfidence` representa o resultado externo da avaliação epistêmica.

Campos mínimos:

    evaluated
    level
    justification

### 9.1. evaluated

Indica se foi encontrada avaliação epistêmica aplicável.

### 9.2. level

Quando `evaluated = true`, deverá ser derivado de `ConfidenceJudgment`.

O Query Service não poderá criar valores de confiança independentes do Kernel.

### 9.3. justification

Quando existir, deverá ser derivada da justificativa do julgamento de confiança.

Quando não existir avaliação epistêmica:

    evaluated = false

e nenhum nível artificial deverá ser criado.

---

## 10. AnswerTrace

`AnswerTrace` representa a rastreabilidade externa da resposta.

Deverá preservar uma sequência ordenada de referências ao conhecimento utilizado.

Exemplo conceitual:

    Execução da Ação 210V
          ↓
    Capacitação dos agricultores
          ↓
    Participação dos agricultores
          ↓
    Lista de presença

A primeira implementação poderá representar cada passo por:

    reference
    type
    label

Esses dados deverão ser derivados de objetos existentes no Kernel.

O trace não cria novas relações ontológicas.

---

## 11. Projeção e identidade

`AnswerEvidence`, `AnswerSource`, `AnswerConfidence` e `AnswerTrace` são projeções externas.

Eles não constituem novos objetos de conhecimento.

Exemplo:

    KnowledgeEvidence
          ↓
       mapping
          ↓
    AnswerEvidence

A projeção poderá possuir estrutura diferente para proteger consumidores externos contra acoplamento ao Kernel.

Porém sua origem deverá permanecer rastreável.

---

## 12. Mapeamento com o Kernel

O mapeamento mínimo será:

    QueryRequest.subject
        → resolução para conhecimento do Kernel

    AnswerEvidence
        ← KnowledgeEvidence

    AnswerSource
        ← KnowledgeSource

    AnswerConfidence
        ← EpistemicEvaluation
        ← ConfidenceJudgment

    AnswerTrace
        ← KnowledgeGraphQueryEngine
        ← KnowledgeGraphPathFinder
        ← KnowledgeProcessReconstructor
        ← KnowledgeProcessSnapshot

O Query Service poderá combinar mais de uma dessas capacidades para produzir uma única QueryResponse.

---

## 13. Ausência de conhecimento

Não encontrar informação é um resultado válido.

O serviço não deverá fabricar resposta para satisfazer o contrato.

São situações distintas:

    conhecimento encontrado

    conhecimento encontrado sem evidência suficiente

    conhecimento encontrado sem avaliação epistêmica

    conhecimento não encontrado

A primeira implementação deverá preservar essa distinção, ainda que utilize uma representação mínima.

---

## 14. Imutabilidade

Os objetos de contrato deverão ser imutáveis após sua criação.

Listas expostas por QueryResponse deverão ser imutáveis.

Essa regra evita alteração externa de uma resposta já produzida.

---

## 15. Validação

Campos obrigatórios não poderão aceitar:

- null;
- strings vazias;
- strings contendo apenas espaços.

Coleções obrigatórias não poderão ser null.

Quando nenhum elemento existir, deverá ser utilizada coleção vazia.

---

## 16. Cenário inicial — Ação 210V

Consulta estruturada:

    QueryRequest

    id      = query-210v-001
    subject = capacitacao-agricultores
    intent  = VERIFY_OCCURRENCE

    context
      processReference = acao-210v

O Query Service deverá resolver o subject utilizando conhecimento existente no Kernel.

Resposta conceitual:

    QueryResponse

    requestId
      query-210v-001

    answer
      A capacitação possui registro de realização.

    evidence
      Participação dos agricultores

    source
      Lista de presença / ACPRM

    confidence
      HIGH

    trace
      Execução da Ação 210V
      → Capacitação dos agricultores
      → Participação dos agricultores
      → Lista de presença

Essa resposta deverá ser produzida sem:

- regra específica para acao-210v;
- regra específica para agricultura;
- regra específica para ACPRM;
- alteração no Kernel;
- nova relação ontológica.

---

## 17. Primeiro escopo executável

A primeira implementação não precisa executar todos os QueryIntent definidos.

A prova mínima deverá implementar:

    VERIFY_OCCURRENCE

e demonstrar:

    QueryRequest
         ↓
    resolução do subject
         ↓
    consulta ao Kernel
         ↓
    evidência
         ↓
    fonte
         ↓
    confiança
         ↓
    trace
         ↓
    QueryResponse

Esse recorte deverá ser suficiente para testar a arquitetura completa sem ampliar prematuramente o serviço.

---

## 18. Fora de escopo

Não pertencem à primeira implementação:

- linguagem natural;
- LLM;
- Portal;
- Chat;
- HTTP;
- REST;
- autenticação;
- banco de dados;
- índice vetorial;
- persistência;
- execução de projetos;
- geração editorial da resposta.

---

## 19. Invariantes

São invariantes deste contrato:

1. QueryRequest não contém linguagem natural como mecanismo de consulta.
2. Query Service resolve referências sem transferir essa responsabilidade ao Kernel.
3. QueryResponse não expõe indiscriminadamente objetos internos do Kernel.
4. projeções externas não criam conhecimento novo.
5. evidências derivam de KnowledgeEvidence.
6. fontes derivam de KnowledgeSource.
7. confiança deriva da camada epistêmica.
8. trace deriva de relações existentes.
9. ausência de informação é representável.
10. nenhuma regra específica da Ação 210V integra o contrato.

---

## 20. Objetos executáveis previstos

Após aprovação deste documento poderão ser implementados:

    QueryRequest
    QueryIntent
    QueryContext
    QueryResponse
    AnswerEvidence
    AnswerSource
    AnswerConfidence
    AnswerTrace

O package base será:

    br.org.tertulia.query.contract

A implementação deverá refletir este contrato e não ampliá-lo sem necessidade demonstrada.

---

## 21. Critério de conclusão do contrato

O contrato estará validado quando permitir implementar o primeiro fluxo real:

    QueryRequest
         ↓
    Query Service
         ↓
    Kernel
         ↓
    QueryResponse

contendo, quando disponíveis:

    answer
    evidence
    source
    confidence
    trace

sem violar as invariantes arquiteturais definidas em `QUERY-SERVICE-ARCHITECTURE.md`.

---

## 22. Próxima etapa

Após a certificação deste documento será criada a fundação Java 21 + Maven.

A implementação começará pelos objetos imutáveis do contrato.

Somente depois será criado o primeiro serviço de orquestração do Kernel.
