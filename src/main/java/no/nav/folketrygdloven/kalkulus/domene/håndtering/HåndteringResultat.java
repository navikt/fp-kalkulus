package no.nav.folketrygdloven.kalkulus.domene.håndtering;

import no.nav.folketrygdloven.kalkulator.modell.beregningsgrunnlag.BeregningsgrunnlagGrunnlagDto;
import no.nav.folketrygdloven.kalkulator.modell.refusjon.FordelingGrunnlag;
import no.nav.foreldrepenger.kalkulus.kontrakt.response.håndtering.Endringer;

import java.util.Optional;

public class HåndteringResultat {

    private final BeregningsgrunnlagGrunnlagDto nyttGrunnlag;
    private final Endringer endring;
    private FordelingGrunnlag fordelingGrunnlag;

    public HåndteringResultat(BeregningsgrunnlagGrunnlagDto nyttGrunnlag, Endringer endring) {
        this.nyttGrunnlag = nyttGrunnlag;
        this.endring = endring;
    }

    public HåndteringResultat(BeregningsgrunnlagGrunnlagDto nyttGrunnlag, FordelingGrunnlag fordelingGrunnlag, Endringer endring) {
        this.nyttGrunnlag = nyttGrunnlag;
        this.endring = endring;
        this.fordelingGrunnlag = fordelingGrunnlag;
    }

    public BeregningsgrunnlagGrunnlagDto getNyttGrunnlag() {
        return nyttGrunnlag;
    }

    public Endringer getEndring() {
        return endring;
    }

    public Optional<FordelingGrunnlag> getFordelingGrunnlag() {
        return Optional.ofNullable(fordelingGrunnlag);
    }
}
