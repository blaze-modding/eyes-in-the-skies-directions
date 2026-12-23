## Launching a Satellite

A satellite must be launched into orbit before a Satellite Dish can use it.
The launch happens on a Launch Pad, powered by a GregTech energy hatch.

### What you need

| Item | Amount |
|---|---|
| Satellite Launch Pad Controller| 1 |
| Blast-proof Concrete | 119 |
| HV Energy Hatch | 1 |
| Heat Resistant Plating | 114 |
| Surveillance Satellite | 1 |

You also need a power source that can supply **480 EU/t** for about 10 seconds
(an HV hatch fed by an HV source is enough), and **open sky** above the pad.

### 1. Build the platform

Place the Launch Pad block on the ground. Surround it with an 11x11 square of
Launch Platform blocks (the pad is the center). Replace any **one** platform
block with an HV Energy Hatch and connect it to power.

```
P P P P P P P P P P P
P P P P P P P P P P P
P P P P P P P P P P P
P P P P P P P P P P P
P P P P P P P P P P P
P P P P P L P P P P H     L = Launch Pad
P P P P P P P P P P P     P = Blast-Proof Concrete
P P P P P P P P P P P     H = HV Energy Hatch (can be anywhere on the square)
P P P P P P P P P P P
P P P P P P P P P P P
P P P P P P P P P P P
```

### 2. Load the satellite

Hold the Surveillance Satellite and right-click the Launch Pad. The chat shows
the satellite's ID, for example `ABCD-1234-EF56-GH789`.

**Write this ID down.** The game never shows it again after launch, and it is
needed to connect a dish to the satellite.

Right-click the pad a second time within 15 seconds to confirm. The satellite
is consumed and loaded into the pad.

### 3. Build the rocket

Build the rocket from Heat Resistant Plating, standing on the pad. It is 17
blocks tall with a 3x3 base. Nothing may be inside the hollow body, and the
5x5 area around it must be clear.

Each diagram is a view from above, centered on the pad (`#` = plating, `.` = air).

**Layer 1: engine base (solid 3x3)**
```
. . . . .
. # # # .
. # # # .
. # # # .
. . . . .
```

**Layers 2-12: body (hollow ring)**
```
. . . . .
. # # # .
. # . # .
. # # # .
. . . . .
```

**Layers 13-15: taper**
```
. . . . .
. . # . .
. # # # .
. . # . .
. . . . .
```

**Layers 16-17: nose**
```
. . . . .
. . . . .
. . # . .
. . . . .
. . . . .
```

### 4. Launch

The moment the last block is placed, the blocks turn into the rocket and a
10-second countdown starts. The rocket lifts off and reaches orbit about 30
seconds later, when the chat says "Satellite is in orbit."

The launch only happens if:

- the satellite is loaded,
- the platform is complete and has a powered energy hatch (480 EU/t),
- the sky above the rocket is open.

If something is missing, the pad tells you what.

### 5. Connect a dish

Build the [Satellite Dish](https://github.com/nolansaada2008-a11y/satellite-dish-directions#readme)


Open the Satellite Dish controller, type the satellite's ID and press
**Connect**. Once connected you can move the satellite and view the 3D terrain map.
Anyone who has the ID can connect their own dish, so share it with your team
and keep it from your enemies.

### Troubleshooting

- **Nothing happens when the rocket is finished:** load a satellite first, and
  check that the platform square has no gaps and that the hatch has power.
- **"The rocket needs open sky":** break any blocks above the rocket.
- **The rocket doesn't form:** every non-plating block in the 5x5 area around it
  must be air, including the hollow center of the body.
- **Lost the ID:** the satellite can't be reached. Launch another one.
