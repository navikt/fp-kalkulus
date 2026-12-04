package no.nav.folketrygdloven.kalkulus.domene.håndtering.overstyring;

import jakarta.enterprise.context.ApplicationScoped;

import no.nav.folketrygdloven.kalkulator.avklaringsbehov.RefusjonOverstyringHåndterer;
import no.nav.folketrygdloven.kalkulator.input.HåndterBeregningsgrunnlagInput;
import no.nav.folketrygdloven.kalkulus.domene.håndtering.BeregningHåndterer;
import no.nav.folketrygdloven.kalkulus.domene.håndtering.DtoTilServiceAdapter;
import no.nav.folketrygdloven.kalkulus.domene.håndtering.HåndteringResultat;
import no.nav.folketrygdloven.kalkulus.domene.håndtering.UtledEndring;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.håndtering.overstyring.OverstyrRefusjonHåndteringDto;

import static no.nav.folketrygdloven.kalkulus.domene.håndtering.mapping.OppdatererDtoMapper.mapOverstyrRefusjonDto;

@ApplicationScoped
@DtoTilServiceAdapter(dto = OverstyrRefusjonHåndteringDto.class, adapter = BeregningHåndterer.class)
class OverstyrRefusjonHåndterer implements BeregningHåndterer<OverstyrRefusjonHåndteringDto> {

    public OverstyrRefusjonHåndterer() {
        // CDI
    }

    @Override
    public HåndteringResultat håndter(OverstyrRefusjonHåndteringDto dto, HåndterBeregningsgrunnlagInput beregningsgrunnlagInput) {
        var resultat = RefusjonOverstyringHåndterer.håndter(beregningsgrunnlagInput, mapOverstyrRefusjonDto(dto));
        var nyttBeregningsgrunnlag = resultat.beregningsgrunnlagGrunnlag();
        var endring = UtledEndring.standard().utled(beregningsgrunnlagInput.getFordelingGrunnlag().orElseThrow(), dto);
        return new HåndteringResultat(nyttBeregningsgrunnlag, resultat.fordelingGrunnlag(), endring);
    }

}
