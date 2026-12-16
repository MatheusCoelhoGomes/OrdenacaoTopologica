# Ordenação Topológica em Java
 
Implementação em Java de um algoritmo de **ordenação topológica** sobre relações de precedência no formato `x < y`, com um **gerador de grafos direcionados acíclicos (DAGs) aleatórios** e uma rotina de **experimentos de desempenho**.
 
Trabalho final desenvolvido na Escola de Informática Aplicada da Universidade Federal do Estado do Rio de Janeiro (UNIRIO).
 
## Sumário
 
- [Sobre o projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Como funciona](#como-funciona)
- [Formato de entrada](#formato-de-entrada)
- [Estrutura do código](#estrutura-do-código)
- [Complexidade](#complexidade)
- [Resultados experimentais](#resultados-experimentais)
- [Observações](#observações)
- [Ambiente de testes](#ambiente-de-testes)
- [Referências](#referências)
- [Autores](#autores)
 
## Sobre o projeto
 
Uma relação de precedência `x < y` indica que `x` deve vir antes de `y`. Quando o conjunto de relações não contém ciclos, ele define uma ordem parcial e é possível dispor todos os elementos em uma sequência linear que respeita todas as precedências: a ordenação topológica. Esse problema aparece no escalonamento de tarefas, na ordem de compilação de módulos e em estruturas de dependência em geral.
 
O programa lê as relações de um arquivo de texto, armazena-as em listas encadeadas de adjacências, informa se o conjunto é parcialmente ordenado e imprime uma ordenação topológica. Também gera DAGs aleatórios para medir o tempo de execução e comparar o resultado com a complexidade teórica.
 
## Funcionalidades
 
- Leitura de relações `x < y` a partir de um arquivo `.txt`, com chaves inteiras não necessariamente sequenciais.
- Construção do grafo por listas de adjacências, com contador de predecessores por vértice.
- Ordenação topológica, com verificação de ordem parcial: se algum vértice não puder ser ordenado, há ciclo.
- Geração de DAGs aleatórios com `n` vértices e `m` arestas, gravados em `grafo.txt` no mesmo formato de entrada.
- Experimentos computacionais com tempo médio de 10 execuções.
 
## Como funciona
 
1. **Leitura.** Cada linha `x < y` insere `x` e `y` na lista principal, se ainda não existirem, e adiciona `y` à lista de sucessores de `x`. O contador de predecessores de `y` é incrementado.
2. **Ordenação.** Os vértices com contador igual a zero são separados em uma fila. Cada vértice retirado da fila é impresso, e o contador de cada um de seus sucessores é decrementado. Quando o contador de um sucessor chega a zero, ele entra na fila.
3. **Verificação.** Se todos os vértices foram retirados (`n == 0`), o conjunto é parcialmente ordenado. Caso contrário, existe ao menos um ciclo.
 
### Geração de grafos
 
`gerarGrafo(nVertice, nAresta)` é inspirado no modelo de Erdős–Rényi. As arestas são sorteadas sobre uma matriz de adjacência triangular, com `x < y` em índices. Por isso todo predecessor de um vértice tem índice menor, o que impede ciclos. Em seguida, as chaves dos vértices são embaralhadas (Fisher-Yates), e as relações são gravadas em `grafo.txt`. O número máximo de arestas é `n(n-1)/2`. Valores maiores resultam em erro.
 
## Formato de entrada
 
Um arquivo de texto com uma relação por linha, no formato `x < y`, em que `x` e `y` são inteiros:
 
```
1 < 2
1 < 3
2 < 4
3 < 4
```

### Configuração em `Main`
 
- **`nomeEntrada`**: arquivo lido na primeira parte do `main` (padrão: `teste.txt`).
- **`nVertices`**: quantidade de vértices do experimento.
- **`nAresta`**: quantidade de arestas. Com o valor `-1`, usa-se o máximo, `n(n-1)/2`.
 
O `main` primeiro ordena o arquivo de entrada e imprime se o conjunto é parcialmente ordenado. Depois executa `executarTesteGrafo(nVertices, nAresta)`, que gera um grafo, ordena 10 vezes e retorna o tempo médio em milissegundos.
 
## Estrutura do código
 
| Classe / método | Função |
|---|---|
| `Main` | Ponto de entrada: ordena o arquivo de entrada e dispara os experimentos. |
| `OrdenacaoTopologica` | Classe principal. Atributos: `prim` (primeiro `Elo` da lista) e `n` (número de elementos). |
| `Elo` (classe interna) | Vértice do grafo: `chave`, `listaSuc`, `contador` (predecessores) e `prox`. |
| `EloSuc` (classe interna) | Elemento da lista de sucessores, modelando uma aresta direcionada. |
| `realizaLeitura(String)` | Lê o arquivo e monta as listas de adjacências. |
| `adicionarLista(int, Elo)` | Busca recursiva por uma chave. Cria o `Elo` se não existir. |
| `adicionarListaSuc(Elo, Elo)` | Adiciona o sucessor e incrementa seu contador. |
| `debug()` | Imprime cada vértice, seus predecessores e seus sucessores. |
| `executa()` | Executa a ordenação topológica e retorna `true` se o conjunto é parcialmente ordenado. |
| `gerarGrafo(int, int)` | Gera um DAG aleatório e grava em `grafo.txt`. |
| `executarTesteGrafo(int, int)` | Gera o grafo e retorna o tempo médio de 10 execuções de `executa()`. |
 
## Complexidade
 
Sendo `n` o número de vértices e `m` o de arestas:
 
| Método | Complexidade |
|---|---|
| `adicionarLista` | O(n) |
| `adicionarListaSuc` | O(1) |
| `realizaLeitura` | O(m · n) |
| `debug` | O(n + m) |
| `executa` | O(n + m) |
| `gerarGrafo` | Ω(n^2) |
 
Em grafos densos, `m` cresce com `n²`, então o custo esperado de `executa()` nos experimentos é O(n²).
 
## Resultados experimentais
 
Grafos com o número **máximo** de arestas (`n(n-1)/2`), tempo médio de 10 execuções de `executa()`:
 
| Vértices (n) | Arestas (m) | Tempo médio (ms) |
|---:|---:|---:|
| 500 | 124.750 | 784 |
| 1.000 | 499.500 | 3.012 |
| 5.000 | 12.497.500 | 75.088 |
| 7.000 | 24.496.500 | 136.551 |
| 8.000 | 31.996.000 | 176.713 |
| 9.000 | 40.495.500 | 236.119 |
| 10.000 | 49.995.000 | 314.588 (≈ 5 min 15 s) |
 
Uma regressão linear em escala log-log, a partir de 500 vértices, resultou em um expoente de crescimento de **k ≈ 1,98**, compatível com crescimento quadrático. Esse valor é uma estimativa experimental, não uma demonstração formal da complexidade.
 
```python
import numpy as np
 
n = np.array([500, 1000, 5000, 7000, 8000, 9000, 10000])
t = np.array([784, 3012, 75088, 136551, 176713, 236119, 314588])
k = np.polyfit(np.log10(n), np.log10(t), 1)[0]  # ≈ 1,98
```
 
## Observações
 
- O tempo medido inclui a chamada a `debug()`, que imprime a estrutura do grafo no console. Nos grafos densos, os tempos refletem também o custo dessa impressão.
- A leitura do arquivo (`realizaLeitura`) não entra na medição. Em grafos densos ela é a etapa mais cara do programa, pois cada aresta exige buscas lineares na lista de vértices.
- `executa()` consome a estrutura: ao final, os vértices foram removidos e as listas de sucessores esvaziadas. Para ordenar novamente, é preciso ler o arquivo de novo.
- O arquivo `grafo.txt` é sobrescrito a cada geração.
 
## Ambiente de testes
 
| Item | Configuração |
|---|---|
| Processador | AMD Ryzen 3 3200G (3ª geração), 4 núcleos / 4 threads, 3,60 GHz |
| Memória RAM | 16 GB DDR4 (2 × 2666 MHz) |
| Armazenamento | HD 1 TB 7200 RPM |
| GPU | Radeon Vega 8 Graphics |
| Sistema operacional | Windows 11 Pro 64-bit (25H2) |
| IDE | Eclipse IDE 2026-09 (4.41.0) |
| Java | version "27" 2026-09-15, Java(TM) SE Runtime Environment (build 27+35-2325) |
 
## Referências
 
- Velarde-Martínez, A. (2018). Generación de Grafos Dirigidos Acíclicos mediante Métodos Aleatorios para la Planificación de Tareas. *Conciencia Tecnológica*, (55). Instituto Tecnológico de Aguascalientes. Disponível em: <https://www.redalyc.org/journal/944/94455712004/html/>.
 
## Autores
 
- João Pedro F. Cardoso
- Matheus Coelho Gomes
- Rafael Versiani
 
Escola de Informática Aplicada, UNIRIO, Rio de Janeiro, RJ, Brasil.
 
