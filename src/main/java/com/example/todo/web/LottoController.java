package com.example.todo.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class LottoController {

    private static final int MIN_NUMBER = 1;
    private static final int MAX_NUMBER = 45;
    private static final int PICK_COUNT = 6;
    private static final int MAX_GAME_COUNT = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    @GetMapping("/lotto")
    public String lotto(@RequestParam(defaultValue = "1") int count,
                         @RequestParam(defaultValue = "false") boolean excludePrevious,
                         Model model) {
        int gameCount = Math.max(1, Math.min(count, MAX_GAME_COUNT));

        List<List<Integer>> games = new ArrayList<>();
        Set<Integer> usedNumbers = new HashSet<>();
        for (int i = 0; i < gameCount; i++) {
            List<Integer> numbers = generateNumbers(excludePrevious ? usedNumbers : Set.of());
            games.add(numbers);
            usedNumbers.addAll(numbers);
        }

        model.addAttribute("games", games);
        model.addAttribute("count", gameCount);
        model.addAttribute("excludePrevious", excludePrevious);
        return "lotto/generate";
    }

    private List<Integer> generateNumbers(Set<Integer> exclude) {
        List<Integer> pool = new ArrayList<>();
        for (int i = MIN_NUMBER; i <= MAX_NUMBER; i++) {
            if (!exclude.contains(i)) {
                pool.add(i);
            }
        }
        Collections.shuffle(pool, RANDOM);

        List<Integer> numbers = new ArrayList<>(pool.subList(0, PICK_COUNT));
        Collections.sort(numbers);
        return numbers;
    }
}
