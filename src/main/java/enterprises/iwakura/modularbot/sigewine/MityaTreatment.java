package enterprises.iwakura.modularbot.sigewine;

import enterprises.iwakura.mitya.Mitya;
import enterprises.iwakura.sigewine.core.annotations.Bean;

public class MityaTreatment {

    @Bean
    public Mitya mitya() {
        return new Mitya();
    }
}
