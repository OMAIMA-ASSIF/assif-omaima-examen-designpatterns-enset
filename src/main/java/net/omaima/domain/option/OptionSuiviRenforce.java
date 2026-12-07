package net.omaima.domain.option;

public final class OptionSuiviRenforce implements OptionTarifaire {
    @Override
    public String description() {
        return "Suivi renforcé";
    }

    @Override
    public double supplementDH() {
        return 3.0;
    }
}
