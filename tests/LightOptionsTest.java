package com.jeremykenedy.helioslightfield;

import static org.junit.Assert.*;

import java.util.Random;
import org.junit.Test;

public class LightOptionsTest {
  @Test
  public void resolvesEverySettingChoice() {
    LightOptions slow = LightOptions.resolve("slow", "few", "soft", "solar", false, new Random(1));
    assertEquals(0.48f, slow.speed, 0f);
    assertEquals(4f, slow.density, 0f);
    assertEquals(0.55f, slow.glow, 0f);
    assertEquals(0f, slow.palette, 0f);
    LightOptions fast =
        LightOptions.resolve("fast", "many", "intense", "polar", false, new Random(2));
    assertEquals(1.4f, fast.speed, 0f);
    assertEquals(9f, fast.density, 0f);
    assertEquals(1.4f, fast.glow, 0f);
    assertEquals(1f, fast.palette, 0f);
    LightOptions medium =
        LightOptions.resolve("medium", "balanced", "luminous", "solar", false, new Random(3));
    assertEquals(0.85f, medium.speed, 0f);
    assertEquals(6f, medium.density, 0f);
    assertEquals(1f, medium.glow, 0f);
    int palette = 0;
    for (String value : new String[] {"solar", "polar", "emerald", "rose", "prism"}) {
      assertEquals(
          (float) palette++,
          LightOptions.resolve("slow", "balanced", "luminous", value, false, new Random(1)).palette,
          0f);
      assertTrue(SettingsValues.isSupported("palette", value));
    }
  }

  @Test
  public void randomAndInvalidSettingsResolveWithinSupportedValues() {
    LightOptions random =
        LightOptions.resolve("random", "random", "random", "random", false, new Random(4));
    assertTrue(random.speed == 0.48f || random.speed == 0.85f || random.speed == 1.4f);
    assertTrue(random.density == 4f || random.density == 6f || random.density == 9f);
    assertTrue(random.glow == 0.55f || random.glow == 1f || random.glow == 1.4f);
    assertTrue(random.palette >= 0f && random.palette <= 4f);
    LightOptions invalid =
        LightOptions.resolve("invalid", "invalid", "invalid", "invalid", false, new Random(1));
    assertEquals(0.48f, invalid.speed, 0f);
    assertEquals(6f, invalid.density, 0f);
    assertEquals(1f, invalid.glow, 0f);
    assertEquals(0f, invalid.palette, 0f);
  }

  @Test
  public void globalRandomizationResolvesAllControls() {
    LightOptions result = LightOptions.resolve("slow", "few", "soft", "polar", true, new Random(7));
    assertTrue(result.speed == 0.48f || result.speed == 0.85f || result.speed == 1.4f);
    assertTrue(result.density == 4f || result.density == 6f || result.density == 9f);
    assertTrue(result.glow == 0.55f || result.glow == 1f || result.glow == 1.4f);
    assertTrue(result.palette >= 0f && result.palette <= 4f);
  }

  @Test
  public void validatesSettingsSchemaAndValues() {
    assertTrue(SettingsValues.isSupported("speed", "random"));
    assertTrue(SettingsValues.isSupported("density", "many"));
    assertTrue(SettingsValues.isSupported("glow", "intense"));
    assertTrue(SettingsValues.isSupported("palette", "polar"));
    assertTrue(SettingsValues.isSupported("randomize_all", "false"));
    assertFalse(SettingsValues.isSupported(null, "slow"));
    assertFalse(SettingsValues.isSupported("speed", null));
    assertFalse(SettingsValues.isSupported("speed", "warp"));
    assertFalse(SettingsValues.isSupported("density", "tons"));
    assertFalse(SettingsValues.isSupported("glow", "maximum"));
    assertFalse(SettingsValues.isSupported("palette", "green"));
    assertFalse(SettingsValues.isSupported("randomize_all", "yes"));
    assertFalse(SettingsValues.isSupported("unknown", "anything"));
  }

  @Test
  public void meshCoversEveryRibbonSegmentWithSharedEdges() {
    assertArrayEquals(
        new float[] {-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f}, LightGeometry.quadVertices(), 0f);
    float[] strip = LightGeometry.ribbonVertices();
    assertEquals(1028, strip.length);
    assertEquals(0f, strip[0], 0f);
    assertEquals(1f, strip[strip.length - 4], 0f);
    for (int i = 0; i < strip.length; i += 4) {
      assertEquals(strip[i], strip[i + 2], 0f);
      assertEquals(-1f, strip[i + 1], 0f);
      assertEquals(1f, strip[i + 3], 0f);
      if (i >= 4) assertTrue(strip[i] > strip[i - 4]);
    }
  }

  @Test
  public void controlsKeepOldPreferencesAndExposeSafeQualityChoices() {
    String[] defaults = new String[LightControls.SCHEMA.length];
    for (int i = 0; i < defaults.length; i++) defaults[i] = LightControls.SCHEMA[i][2];
    LightControls normal = new LightControls(defaults, false, new Random(2));
    assertEquals(1920, normal.resolution);
    assertEquals(60, normal.frameRate);
    assertEquals(.016f, normal.thickness, 0f);
    assertEquals(1f, normal.direction, 0f);
    assertFalse(LightControls.supports("missing", "value"));
    assertFalse(LightControls.supports(null, "random"));
    for (int row = 0; row < defaults.length; row++) {
      String[] spec = LightControls.SCHEMA[row];
      for (int choice = 3; choice < spec.length; choice++) {
        assertTrue(SettingsValues.isSupported(spec[0], spec[choice]));
        defaults[row] = spec[choice];
        LightControls result = new LightControls(defaults, false, new Random(3));
        assertTrue(result.thickness > 0 && result.twist > 0 && result.scale > 0);
        assertTrue(result.resolution >= 1280 && result.frameRate >= 15);
      }
      defaults[row] = null;
      new LightControls(defaults, false, new Random(5));
      defaults[row] = "random";
      new LightControls(defaults, false, new Random(5));
      defaults[row] = spec[2];
    }
    LightControls shortValues = new LightControls(new String[0], true, new Random(5));
    assertTrue(shortValues.camera >= 0 && shortValues.shape >= 0 && shortValues.background >= 0);
    assertTrue(shortValues.direction == 1f || shortValues.direction == -1f);
  }
}
