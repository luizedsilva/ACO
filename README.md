# ACO (Ant Colony Optimization) para o Caixeiro Viajante

Ant System com lista de vizinhos mais próximos e regra pseudo-aleatória (q_0), com interface Swing.
Requer OpenJDK 17+ e Apache Ant. O build usa o projeto NetBeans (`build.xml` + `nbproject/`),
então também abre direto no NetBeans.

## Executar

```bash
ant run                                             # interface gráfica
ant run -Dapplication.args="--cli berlin52.txt 42"  # terminal (semente opcional)
ant jar                                             # gera dist/ACO.jar
java -jar dist/ACO.jar --cli berlin52.txt           # executa o jar
ant clean                                           # apaga build/ e dist/
```

No VS Code: Terminal → Run Task → `ant: jar` (ou `Ctrl+Shift+B`). Para executar ou depurar, use as
configurações "ACO (interface gráfica)" ou "ACO (terminal, berlin52)" do painel Run and Debug.

## Parâmetros padrão

15 formigas, 3 iterações, 100 passos, alpha 1, beta 2, rho 0,5, q_0 0, 5 vizinhos.
O feromônio inicial `auto` vale 1/(n·L), onde n é o número de cidades e L é o comprimento do
roteiro guloso pelo vizinho mais próximo. Também é possível digitar um valor fixo no campo.

## Formato dos mapas

Primeira linha: número de cidades. Depois, para cada cidade, três linhas: `x`, `y`, `nome`.
Exemplos: `cidades.txt`, `20cidades.txt`, `att48.txt`, `berlin52.txt`, `bier127.txt`, `a280.txt`.

## Estrutura (`src/aco`)

| Classe            | Papel                                                              |
|-------------------|--------------------------------------------------------------------|
| `Main`            | Ponto de entrada (GUI ou `--cli`)                                  |
| `JanelaACO`       | Janela principal; executa o algoritmo em segundo plano (SwingWorker) |
| `PainelMapa`      | Desenho das cidades e do melhor roteiro                            |
| `ColoniaFormigas` | Algoritmo ACO, independente da interface                           |
| `Parametros`      | Parâmetros validados do ACO                                        |
| `Mapa`, `Cidade`  | Leitura do arquivo, distâncias e vizinhos mais próximos            |
| `Formiga`         | Roteiro, cidades visitadas e comprimento                           |

## Licença

MIT — veja [LICENSE](LICENSE).
