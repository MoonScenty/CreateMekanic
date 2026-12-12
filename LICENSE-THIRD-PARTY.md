# Third-party notices

Create: Mekanic contains code derived from the project below. Its licence is reproduced in full,
as that licence requires.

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

Create's code is MIT; only its `assets/` are reserved.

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

