/**
 * Módulo principal de HollowForge.
 * Define las dependencias y exportaciones del juego Java RPG.
 */
module dev.hollowforge {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.media;
    requires javafx.web;
    requires java.desktop;
    requires java.logging;
    requires java.net.http;
    requires org.json;

    opens dev.hollowforge.presentation.fxml to javafx.fxml;
    exports dev.hollowforge.app;
    exports dev.hollowforge.engine.core;
    exports dev.hollowforge.engine.config;
    exports dev.hollowforge.engine.game;
    exports dev.hollowforge.engine.rendering;
    exports dev.hollowforge.engine.audio;
    exports dev.hollowforge.engine.navigation;
    exports dev.hollowforge.world.block;
    exports dev.hollowforge.world.chunk;
    exports dev.hollowforge.world.entity;
    exports dev.hollowforge.world.generation;
    exports dev.hollowforge.domain.entity;
}
