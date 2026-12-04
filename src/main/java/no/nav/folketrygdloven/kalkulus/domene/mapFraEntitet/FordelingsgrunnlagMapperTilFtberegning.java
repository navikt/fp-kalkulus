package no.nav.folketrygdloven.kalkulus.domene.mapFraEntitet;

import static no.nav.folketrygdloven.kalkulus.domene.mappers.VerdityperMapper.beløpFraDao;

import no.nav.folketrygdloven.kalkulator.modell.refusjon.FordelingGrunnlag;
import no.nav.folketrygdloven.kalkulator.modell.refusjon.Refusjonsandel;
import no.nav.folketrygdloven.kalkulator.modell.refusjon.Refusjonsperiode;
import no.nav.folketrygdloven.kalkulator.tid.Intervall;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.fordeling.FordelingGrunnlagEntitet;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.fordeling.RefusjonsandelEntitet;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.fordeling.RefusjonsperiodeEntitet;
import no.nav.folketrygdloven.kalkulus.felles.JournalpostId;

public final class FordelingsgrunnlagMapperTilFtberegning {

    private FordelingsgrunnlagMapperTilFtberegning() {
    }

    public static FordelingGrunnlag mapGrunnlag(FordelingGrunnlagEntitet grunnlag) {
        return new FordelingGrunnlag(grunnlag.getRefusjonsandeler().stream()
            .map(FordelingsgrunnlagMapperTilFtberegning::mapAndel)
            .toList());
    }

    private static Refusjonsandel mapAndel(RefusjonsandelEntitet andel) {
        return new Refusjonsandel(
            IAYMapperTilKalkulus.mapArbeidsgiver(andel.getArbeidsgiver()),
            IAYMapperTilKalkulus.mapArbeidsforholdRef(andel.getArbeidsforholdRef()),
            andel.getKilde(),
            andel.getJournalpostId().map(JournalpostId::new).orElse(null),
            andel.getRefusjonsperioder().stream()
                .map(FordelingsgrunnlagMapperTilFtberegning::mapPeriode)
                .toList());
    }

    private static Refusjonsperiode mapPeriode(RefusjonsperiodeEntitet periode) {
        return new Refusjonsperiode(
            Intervall.fraOgMedTilOgMed(periode.getPeriode().getFomDato(), periode.getPeriode().getTomDato()),
            beløpFraDao(periode.getRefusjonPrMnd()),
            periode.getUtfall(),
            periode.getUtfallÅrsak());
    }
}
