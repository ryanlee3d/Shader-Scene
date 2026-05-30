# Shader Scene

A real-time OpenGL shader scene built to showcase advanced rendering techniques, animated scene states, and interactive camera/light controls.

The scene centers on a tower environment that transitions through a looping day/night and weather cycle. Over time, the world shifts between clear daylight, nighttime, storm conditions, and a short foggy period after the storm clears. The cycle controls the sun and moon positions, star visibility, clouds, rain, fog, flower growth/wilting, rising water, and ground texture changes.

## Features

* Dynamic day/night and weather cycle
* Shadow mapping for the tower, clouds, flowers, and terrain
* Normal mapping on the tower
* Environment mapping on raindrops and rising water
* Fog, blending, and transparency effects
* Geometry shader animation for stars
* Tessellated terrain using a height map
* Interactive camera movement
* Controllable lighting mode and light position

## Controls

### Camera Controls

| Key                        | Action                                                                    |
| -------------------------- | ------------------------------------------------------------------------- |
| W / S                      | Move forward / backward                                                   |
| A / D                      | Strafe left / right                                                       |
| Up Arrow / Down Arrow      | Pitch camera up / down                                                    |
| Left Arrow / Right Arrow   | Yaw camera left / right                                                   |
| Q / E                      | Move up / down relative to the camera                                     |
| Space                      | Show / hide axis                                                          |
| M                          | Show / hide light marker                                                  |
| P                          | Toggle positional lighting between sun-controlled and manually controlled |
| Esc                        | Exit                                                                      |

### Light Controls

| Key          | Action                            |
| ------------ | --------------------------------- |
| 1 / Numpad 1 | Move light left                   |
| 2 / Numpad 2 | Move light right                  |
| 3 / Numpad 3 | Move light backward on the Z axis |
| 4 / Numpad 4 | Move light forward on the Z axis  |
| 5 / Numpad 5 | Move light up on the Y axis       |
| 6 / Numpad 6 | Move light down on the Y axis     |
| L            | Toggle light on / off             |

## Sources and Credits

### Models

* Tower and clouds were created in Blender.
* Glass diamond was manually modeled.
* Ground plane was manually created.
* Star model:
  https://sketchfab.com/3d-models/gold-star-5296c3fcf6c24e99a07de7cc77cb1209
  Credit: AnshiNoWara
  License: CC BY 4.0
  https://creativecommons.org/licenses/by/4.0/
* Flower buds model:
  https://sketchfab.com/3d-models/flower-buds-cf31779b755c41bf97d1e95567e27a2f
  Credit: Laser Design
  License: CC BY 4.0
  https://creativecommons.org/licenses/by/4.0/

### Textures

* Mud texture:
  https://texturelabs.org/textures/soil_120/
* Cloud texture:
  https://texturelabs.org/textures/sky_166/
* Star texture was included with the star model by AnshiNoWara:
  https://sketchfab.com/3d-models/gold-star-5296c3fcf6c24e99a07de7cc77cb1209

### Normal Map

* The brick normal map was generated from brick.jpg using SmartNormal:
  https://smart-page.net/smartnormal/

### Cube Map

* Cubemap_Sky_24-512x512.png from OpenGameArt:
  https://opengameart.org/content/cloudy-skyboxes-0
  Credit: Screaming Brain Studios
  License: CC0 / Public Domain
  https://creativecommons.org/publicdomain/zero/1.0/
* Cube map splitter used to create the six cube map sides:
  https://screamingbrainstudios.itch.io/cubemap-splitter

### Height Map

* Terrain height map source:
  https://gamedevgary.itch.io/50-free-terrain-heightmaps

## License

This project is intended to be open source. 
