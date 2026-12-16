package no.nav.folketrygdloven.kalkulus.domene.rest;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import no.nav.folketrygdloven.kalkulator.guitjenester.BeregningsgrunnlagGuiTjeneste;
import no.nav.folketrygdloven.kalkulator.guitjenester.KalkulatorGuiInterface;
import no.nav.folketrygdloven.kalkulator.simulering.KalkulatorSimuleringInterface;
import no.nav.folketrygdloven.kalkulator.simulering.KalkulatorSimuleringTjeneste;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.kobling.KoblingEntitet;
import no.nav.folketrygdloven.kalkulus.domene.mappers.MapFraKalkulator;
import no.nav.folketrygdloven.kalkulus.domene.tjeneste.beregningsgrunnlag.BeregningsgrunnlagRepository;
import no.nav.folketrygdloven.kalkulus.response.fordelingsgrunnlag.gui.FordelingGrunnlagDto;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.input.KalkulatorInputDto;
import no.nav.foreldrepenger.konfig.Environment;

import java.util.Optional;

@ApplicationScoped
public class SimulerRefusjonTjeneste {
    private BeregningsgrunnlagRepository beregningsgrunnlagRepository;
    private final KalkulatorSimuleringInterface kalkulatorSimuleringTjeneste = new KalkulatorSimuleringTjeneste();
    private final KalkulatorGuiInterface dtoTjeneste = new BeregningsgrunnlagGuiTjeneste();

    SimulerRefusjonTjeneste() {
        // CDI
    }

    @Inject
    public SimulerRefusjonTjeneste(BeregningsgrunnlagRepository beregningsgrunnlagRepository) {
        this.beregningsgrunnlagRepository = beregningsgrunnlagRepository;
    }

    public Optional<FordelingGrunnlagDto> simulerRefusjonsvilkår(KoblingEntitet kobling, KalkulatorInputDto kalkulatorInputDto) {
        if (Environment.current().isProd()) {
            return Optional.empty();
        }
        var beregningsgrunnlag = beregningsgrunnlagRepository.hentBeregningsgrunnlagGrunnlagEntitet(kobling.getId());
        var beregningsgrunnlagInput = MapFraKalkulator.mapFraKalkulatorInputTilBeregningsgrunnlagInput(kobling, kalkulatorInputDto, beregningsgrunnlag);
        var resultat = kalkulatorSimuleringTjeneste.simulerRefusjonskrav(beregningsgrunnlagInput);
        return Optional.of(dtoTjeneste.lagFordelingsgrunnlagDto(resultat, Optional.empty()));
    }
}
