package ru.kovalenko.pokemon_fight.utils;

import lombok.experimental.UtilityClass;

import java.util.Random;

@UtilityClass
public class RandomUtil {
    Random rand = new Random();

    public int getRandomInt(int min, int max) {
        return rand.nextInt(max - min) + min;
    }
}
