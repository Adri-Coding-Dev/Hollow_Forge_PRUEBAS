package dev.hollowforge.domain.entity;

/**
 * Representa las estadisticas principales de un jugador.
 * Gestiona la salud, el nivel, la experiencia y la curacion del personaje.
 */
public class PlayerStats {
    // Salud actual del jugador
    private int health;
    // Salud maxima que puede tener el jugador
    private int maxHealth;
    // Nivel actual del jugador
    private int level;
    // Experiencia acumulada del jugador
    private int experience;
    // Experiencia necesaria para alcanzar el siguiente nivel
    private int experienceToNextLevel;

    /**
     * Crea las estadisticas de un jugador con una salud maxima inicial.
     * El nivel comienza en 1 y la experiencia en 0.
     * @param maxHealth salud maxima del jugador
     */
    public PlayerStats(int maxHealth) {
        this.health = maxHealth;
        this.maxHealth = maxHealth;
        this.level = 1;
        this.experience = 0;
        this.experienceToNextLevel = 100;
    }

    // Devuelve la salud actual
    public int getHealth() { return health; }
    // Devuelve la salud maxima
    public int getMaxHealth() { return maxHealth; }
    // Devuelve el nivel actual
    public int getLevel() { return level; }
    // Devuelve la experiencia acumulada
    public int getExperience() { return experience; }
    // Devuelve la experiencia requerida para subir de nivel
    public int getExperienceToNextLevel() { return experienceToNextLevel; }

    /**
     * Aplica dano al jugador, reduciendo su salud sin bajar de cero.
     * @param amount cantidad de dano a aplicar
     */
    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    /**
     * Cura al jugador, aumentando su salud sin superar el maximo.
     * @param amount cantidad de salud a recuperar
     */
    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    /**
     * Anade experiencia al jugador y gestiona las subidas de nivel.
     * Si la experiencia supera el umbral, se sube de nivel automaticamente.
     * @param xp cantidad de experiencia a anadir
     */
    public void addExperience(int xp) {
        experience += xp;
        // Bucle que permite multiples subidas de nivel con la experiencia acumulada
        while (experience >= experienceToNextLevel) {
            experience -= experienceToNextLevel;
            levelUp();
        }
    }

    /**
     * Incrementa el nivel del jugador, aumenta la salud maxima
     * y calcula la experiencia necesaria para el siguiente nivel.
     */
    private void levelUp() {
        level++;
        maxHealth += 10;
        health = maxHealth;
        experienceToNextLevel = (int)(experienceToNextLevel * 1.5);
    }
}
