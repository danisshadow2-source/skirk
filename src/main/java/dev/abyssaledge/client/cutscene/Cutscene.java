package dev.abyssaledge.client.cutscene;

import java.util.List;

/** duration в тиках; fxStart/fxPeak — нарастание шейдера. */
public record Cutscene(List<Keyframe> frames, int duration, float fxStart, float fxPeak) { }
