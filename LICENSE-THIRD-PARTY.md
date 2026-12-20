# Third-party notices

Create: Mekanic contains code and assets derived from the projects below. Their licences are
reproduced in full, as those licences require.

---

## Create

Forked from Create rather than extended:

- `EnrichingBehaviour` - Create's `PressingBehaviour`. The press sound is played inline with
  nothing to override, so the class is owned here to play the enricher's own sound. The basin mode
  is removed, since the enricher reads Mekanism recipes rather than basin recipes.
- `BeltEnrichingCallbacks` - Create's `BeltPressingCallbacks`, changed to consume as many items as
  the Mekanism recipe asks for instead of always one. Create's copy is package-private and typed
  against its own behaviour, so forking the one requires the other.
- `CMStress`, `CMConfigs` - modelled on Create's `CStress` and `AllConfigs`. Create does not let
  other mods write into its own stress config, so an addon has to keep one of its own.
- `VatBlock`, `VatBlockEntity` - Create's `MechanicalMixerBlock` and `MechanicalMixerBlockEntity`,
  trimmed to the processing loop and changed to look up and apply Mekanism recipes against the
  basin instead of Create's basin recipes.
- `MechanicalCrusherBlock`, `MechanicalCrusherBlockEntity`, `MechanicalCrusherRenderer` - Create's
  `MillstoneBlock`, `MillstoneBlockEntity` and `MillstoneRenderer`, changed to run Mekanism's
  crushing recipes.
- `MechanicalSawmillBlock`, `MechanicalSawmillBlockEntity`, `MechanicalSawmillRenderer` - Create's
  `SawBlock`, `SawBlockEntity` and `SawRenderer`, reduced to the upward-facing item processing and
  changed to run Mekanism's sawing recipes.
- The JEI categories and the `Animated*` classes under `compat/jei` - modelled on Create's JEI
  categories and their `Animated*` classes.

Create's code is MIT; its `assets/` are all rights reserved. None of those files are included here:
models that use Create's art refer to it by its `create:` path, so it is loaded from Create itself.

Source: <https://github.com/Creators-of-Create/Create>

```
MIT License

Copyright (c) The Create Team / The Creators of Create

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## Mekanism

- The machine crafting recipes under `data/createmekanic/recipe` - modelled on the recipes of the
  Mekanism machines they stand in for.

Source: <https://github.com/mekanism/Mekanism>

```
MIT License

Copyright (c) 2017-2025 Aidan C. Brady

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## Create: Vintage Improvements

- The models of the Mechanical Injection Chamber, Mechanical Crystallizer and Mechanical Oxidizer -
  from its vacuum chamber.
- The models of the Purification Vibrator, Mechanical Dissolution Chamber and Mechanical Isotopic
  Centrifuge - from its vibrating table. Parts of the Mechanical Condensentrator's model - from its
  centrifuge.

By Negodya1, who declares the mod's licence as MIT in its metadata.

Source: <https://github.com/Negodya1/Create-Vintage-Improvements>

```
MIT License

Copyright (c) Negodya1

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
