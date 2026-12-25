package net.mbrams.handstacz;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;

public final class StillBehavior implements StationBehavior {
    private final StationView view;

    public StillBehavior(StationView view) {
        this.view = view;
    }
}