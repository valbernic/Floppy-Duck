# Floppy Duck

Juego de escritorio en Java con Swing, inspirado en Flappy Bird. Trabajo Final de **Lenguajes de Programación III** (Ingeniería de Sistemas, UCSM).

El jugador hace saltar a un pato entre tuberías; cada tubería superada suma un punto y los 10 mejores puntajes se guardan en un ranking persistente (archivo CSV).

<img width="1918" height="1137" alt="Captura de pantalla 2026-12-07 102703" src="https://github.com/user-attachments/assets/3f9f0f03-acd0-4957-8197-70b0cfe17d5c" />
<img width="1918" height="1140" alt="Captura de pantalla 2026-12-07 102521" src="https://github.com/user-attachments/assets/3d950c7f-ee33-4ef6-80d7-a8fe76553dc6" />
<img width="1918" height="1137" alt="Captura de pantalla 2026-12-07 102646" src="https://github.com/user-attachments/assets/01f65baa-055e-437d-bd0a-8a7129fa87ea" />


## Integrantes

| Integrante |
|---|
| Olivares Villavicencio Dilan Joaquin |
| Peralta Chavéz Adriano Kalet |
| Valdivia Bernal Nicolás Francessco Rodrigo |

## Cómo ejecutar

Requisito: **JDK 21** o superior.

**Opción 1: Eclipse**

1. Clonar el repositorio: `git clone <URL-del-repositorio>`.
2. `File > Import > Existing Projects into Workspace` y elegir la carpeta clonada (la raíz del repositorio es el proyecto de Eclipse).
3. Ejecutar la clase `Main.Main` (`src/Main/Main.java`).

**Opción 2: línea de comandos**

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java" ! -name module-info.java)
java -cp out Main.Main
```

El ranking se lee de `ranking.csv` y se guarda en él, en la carpeta desde donde se ejecuta el comando.

## Controles

| Acción | Control |
|---|---|
| Saltar (jugador 1) | `ESPACIO` o clic del ratón |
| Saltar (jugador 2, modo coop) | `↑` |
| Cambiar dificultad | Lista desplegable *Dificultad* (Fácil / Difícil) |
| Modo de 2 jugadores | Casilla *2 jugadores (coop)* |
| Deshacer / Rehacer | Menú *Editar* |
| Borrar un puntaje | Pestaña *Ranking* → seleccionar fila → *Borrar puntaje seleccionado* |
| Importar / Exportar ranking | Menú *Archivo* (archivos `.csv`) |

## Arquitectura (MVC)

```
(raíz del repositorio = proyecto de Eclipse)
├── README.md
├── ranking.csv                      ranking guardado
├── docs/                            capturas de pantalla del README
└── src/
    ├── Main/Main.java               punto de entrada (SwingUtilities.invokeLater)
    ├── modelo/                      reglas y datos, sin javax.swing ni System.out
    │   ├── GameModel, GameObject, Duck, Pipe, GameState
    │   └── ScoreEntry, ScoreRepository, RankingFileException
    ├── vista/                       Swing, sin reglas de negocio
    │   ├── MainFrame, GamePanel
    │   └── RankingTableModel, ScoreCellRenderer
    ├── controlador/GameController   conecta modelo y vista; bucle de juego; SwingWorker
    ├── patrones/
    │   ├── observer/GameObserver
    │   ├── strategy/DifficultyStrategy, EasyStrategy, HardStrategy
    │   └── command/Command, CommandHistory, ChangeDifficultyCommand, DeleteScoreCommand
    └── pruebas/PruebasModelo        pruebas del modelo sin ventana
```

## Patrones de diseño

| Patrón | Dónde | Para qué |
|---|---|---|
| **Observer** | `GameModel` (sujeto), `GamePanel` y `RankingTableModel` (observadores) | El tablero y la tabla de ranking se actualizan solos; el modelo no conoce Swing |
| **Strategy** | `DifficultyStrategy` con `EasyStrategy` y `HardStrategy` | Velocidad, hueco e intervalo de las tuberías cambian en ejecución sin `if/switch` |
| **Command** | `Command`, `CommandHistory`, `ChangeDifficultyCommand`, `DeleteScoreCommand` | Deshacer y rehacer el cambio de dificultad y el borrado de puntajes |

## Swing

- `JFrame` con `JTabbedPane` (Juego / Ranking), `JMenuBar` (Archivo, Editar, Ayuda), `JComboBox`, `JButton`, `JCheckBox`.
- `JTable` con `AbstractTableModel` propio (`RankingTableModel`) y renderer personalizado (`ScoreCellRenderer`).
- `JFileChooser` con filtro CSV, `JOptionPane` para el nombre del récord y los errores.
- `SwingWorker` con `JProgressBar` para importar y exportar el ranking sin congelar la ventana.

## Pruebas

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java" ! -name module-info.java)
java -cp out pruebas.PruebasModelo
```

Debe terminar con `TODAS LAS PRUEBAS OK` (23 comprobaciones: partida, Observer, Strategy, Command, ranking, CSV y modo cooperativo).

## Uso de IA

Se usó Claude (Anthropic) como apoyo para redactar el informe y este README, herramienta de orientación y consulta durante el desarrollo de los diagramas UML y revisar el código contra los lineamientos. Detalle completo en la sección 8 del informe.
