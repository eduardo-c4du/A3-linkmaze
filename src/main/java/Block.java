package src.main.java;

import java.awt.Image;

public class Block {
    int x, y, width, height, tileSize;
    Image image;
    int startX, startY;
    char direction = 'U'; // U D L R
    int velocityX = 0, velocityY = 0, speedMultiplier = 1;
    String type; // tipo do bloco: "goblinoFacil", "goblinoMedio", etc.

    public Block(Image image, int x, int y, int width, int height, int tileSize, String type) {
        this.image = image;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.startX = x;
        this.startY = y;
        this.tileSize = tileSize;
        this.type = type;

        // Define o speedMultiplier com base no tipo
        switch(type) {
            case "goblinMedio":
                this.speedMultiplier = 2;
                break;
            case "goblinDificil":
                this.speedMultiplier = 3;
                break;
            case "goblinBoss":
                this.speedMultiplier = 4;
                break;
            case "zelda":
                this.speedMultiplier = 1;
                break;
            default:
                this.speedMultiplier = 1;
                break;
        }
        updateVelocity(); // Atualiza a velocidade ao criar o bloco para garantir movimento
    }

    // Construtor antigo (deprecated) para compatibilidade - não define type
    public Block(Image image, int x, int y, int width, int height, int tileSize) {
        this(image, x, y, width, height, tileSize, "default");
    }

    void updateDirection(char direction) {
        char prevDirection = this.direction;
        this.direction = direction;
        updateVelocity();

        int newX = x + velocityX;
        int newY = y + velocityY;

        boolean canMove = true;
        for (Block wall : PacMan.walls) {
            Block temp = new Block(null, newX, newY, width, height, tileSize, "default");
            if (PacMan.collision(temp, wall)) {
                canMove = false;
                break;
            }
        }

        if (canMove) {
            x = newX;
            y = newY;
        } else {
            this.direction = prevDirection; // Reverte a direção se não puder mover
            updateVelocity();
        }
    }

    void updateVelocity() {
        int baseSpeed = tileSize / 4;
        int speed = baseSpeed * speedMultiplier;

        switch (this.direction) {
            case 'U':
                this.velocityX = 0;
                this.velocityY = -speed;
                break;
            case 'D':
                this.velocityX = 0;
                this.velocityY = speed;
                break;
            case 'L':
                this.velocityX = -speed;
                this.velocityY = 0;
                break;
            case 'R':
                this.velocityX = speed;
                this.velocityY = 0;
                break;
            default:
                this.velocityX = 0;
                this.velocityY = 0;
                break;
        }
    }

    void reset() {
        this.x = this.startX;
        this.y = this.startY;
        // Não zera velocidade para manter o movimento após o reset
        updateVelocity(); // Atualizar a velocidade de acordo com a direção atual
    }
}

