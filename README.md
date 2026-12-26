# Cairns and Carts
*A Modfest: Sidequest entry about scenic transportation!*

---

This mod's intent is to let map-makers and players setup and establish known good paths for players and carts with lore for scenic (albeit "slow") transportation!

### Cairns
Cairns will be set points for marking paths and POIs with lore blurbs, a timestamp of it being made, and who made it.
Most/all Cairns are intended to be tied to blocks but can be ephemeral points as well.

Cairns may also have the ability to let players autowalk to a known Cairn if they'd rather walk than ride Carts.

### Carts
Carts will be entity-pulled wagons/carts for transportation. Entities allowed to pull Carts will be tagged.
NPC-driven carts will also exist as a way to autonomously transport players around maps following known Cairns and/or randomly marked positions based upon scheduling akin to Create trains.
NPC-driven carts can also be given a random position to go to and attempt to follow known Cairns up until the nearest Cairn to the location for direct travel.

---

### To Do:
- [ ] Cairns
	- [X] Node graph
	- [ ] A* pathfinding
	- [ ] Caching paths
	- [ ] Blocks and registration API
	- [ ] Autowalk as debug and testing
- [ ] Drivable Carts
	- [ ] "Headless" Carts as debug and testing
	- [ ] Entity-pulled Carts
	- [ ] NPC-driven Carts
	- [ ] Scheduling
	- [ ] Direct Travel

![Made for Modfest: Sidequest banner](https://raw.githubusercontent.com/ModFest/art/3705d18d1462d1e6587555538be53be667a3d359/badge/svg/sidequest/cozy.svg)
