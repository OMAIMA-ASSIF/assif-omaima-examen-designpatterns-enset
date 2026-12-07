package net.omaima.domain.option;

public final class OptionManutentionSpeciale implements OptionTarifaire {
    @Override
    public String description() {
        return "Manutention spéciale";
    }

    @Override
    public double supplementDH() {
        return 7.0;
    }
}
