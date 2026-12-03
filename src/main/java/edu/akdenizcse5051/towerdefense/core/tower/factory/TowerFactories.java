package edu.akdenizcse5051.towerdefense.core.tower.factory;

import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Lookup of the creator for each tower type. */
public final class TowerFactories {

    private static final Map<TowerType, TowerFactory> FACTORIES = new EnumMap<>(TowerType.class);

    static {
        List.of(new ArcherTowerFactory(), new CannonTowerFactory(), new IceTowerFactory())
                .forEach(f -> FACTORIES.put(f.type(), f));
    }

    private TowerFactories() {
    }

    public static TowerFactory forType(TowerType type) {
        return FACTORIES.get(type);
    }
}
