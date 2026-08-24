# 🐣 Chuckie Egg Simplificado — Game Engine em Java

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![POO](https://img.shields.io/badge/Unidade%20Curricular-POO-blue.svg)](#)
[![JUnit](https://img.shields.io/badge/Tests-JUnit%205-green.svg)](https://junit.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](#)

Este projeto consiste na implementação de um **Motor de Jogo 2D (Game Engine)** desenvolvido em **Java** para a disciplina de **Programação Orientada por Objetos (POO)** na Universidade do Algarve (UALG).

O jogo é uma recriação adaptada e inspirada no clássico **Chuckie Egg**, contendo mecânicas de física 2D, inteligência de inimigos, progressão por ciclos e gestão de pontuações.

---

## 🎯 Sobre o Jogo

O objetivo do jogador é guiar o agricultor ao longo de **5 níveis únicos**, desviar-se dos perigos e apanhar todos os ovos para avançar no jogo.

### 🐥 Inimigos & Perigos
- **Galinhas:** Movem-se pelas plataformas e podem comer os grãos de milho espalhados pelo mapa.
- **Galos:** Sobem e descem escadas ativamente e movem-se a uma velocidade superior à das galinhas.
- **Galo Gigante:** Um obstáculo de grande dimensão que impõe desafios adicionais ao posicionamento do jogador.
- **Máquina de Penas:** Dispara penas periodicamente na direção do jogador, exigindo esquivas rápidas.

### 🌽 Objetivos & Mecânicas
- **Colecionáveis Primários (Ovos):** Para passar de nível, o jogador é obrigado a apanhar/comer **todos os ovos** presentes no mapa.
- **Colecionáveis Secundários (Milho):** Concedem pontos adicionais. No entanto, as galinhas também os podem comer se chegarem a eles primeiro, fazendo com que desapareçam do mapa!
- **Sistema de Ciclos (Loop de Dificuldade):** Ao completar com sucesso os 5 níveis, o jogo reinicia num novo ciclo onde a velocidade de todos os inimigos é aumentada.
- **Top 5 High Scores:** Sistema de persistência de pontuação que regista e guarda localmente as 5 melhores pontuações de sempre.
- **Controlos de Atalho:**
  - `R` — Recomeçar o jogo instantaneamente.
  - `Q` — Sair do jogo .

---

## 📂 Estrutura do Projeto

```text
Parte_2/
├── imagens/        # Sprites e recursos visuais do jogo
├── levels/         # Ficheiros de configuração/layout dos 5 níveis
├── src/            # Código-fonte Java (modelo, interface gráfica e lógica)
├── javadoc.html    # Ponto de entrada da documentação Javadoc gerada
└── Parte_2.iml     # Ficheiro de projeto do IntelliJ IDEA
