package net.omaima.domain.observer;

import net.omaima.domain.enums.StatutExpedition;

import java.time.Instant;

public record ChangementEtat(StatutExpedition ancienEtat, StatutExpedition nouvelEtat, Instant dateChangement) {
}
