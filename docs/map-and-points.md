Map and Monitoring Points

The Map tab shows every monitoring point on an OpenStreetMap base map
(osmdroid, no API key needed). Each marker is coloured by that point's
latest health score, so problem spots are visible at a glance before
opening any detail page.

## Marker colours and score bands

| Marker | Band | Latest score | Meaning |
| --- | --- | --- | --- |
| Green | Good | 70–100 | Few visible pollution signs at the last visit |
| Amber | Moderate | 40–69 | Some litter, algae, discolouration or odour recorded |
| Red | Poor | Below 40 | Heavy visible pollution signs; also raises an anomaly flag |
| Grey | No data | — | Point exists but has no observation yet |

The same legend is shown under the map in the app
("● Good 70+ · ● Moderate 40–69 · ● Poor <40 · ● No data"), and the
band cut-offs (70 and 40) are the same ones used by the scoring formula
and the Trends chart guides, so a point's colour means the same thing on
every screen.

The score is a visual-indicator score from field observations
(water colour, litter, algae, odour, confirmed AI labels). It is not a
laboratory water-quality measurement.

## Monitoring points

Eight seeded points cover the campus water bodies and the rivers they
flow into:

| Point | Water body | Notes |
| --- | --- | --- |
| Tasik Varsiti — North Bank | Tasik Varsiti | Path-side bank |
| Tasik Varsiti — South Outlet | Tasik Varsiti | Outlet near walkway |
| Tasik Varsiti — West Bank | Tasik Varsiti | Varsity Lake Park shore |
| Sungai Anak Air Batu — Bridge | Sungai Anak Air Batu | Viewed from bridge/path only |
| Rimba Ilmu Stream — Botanic Garden | Rimba Ilmu Stream | Natural stream; recalibrate on site |
| Sungai Pantai — Campus Reach | Sungai Pantai | Concrete channel beside Tasik Varsiti; bank/path only |
| Sungai Pantai — Jalan Pantai Baharu Bridge | Sungai Pantai | Viewed from bridge only |
| Sungai Klang — Abdullah Hukum (off-campus) | Sungai Klang | Off-campus downstream point near Abdullah Hukum bridge |

Marker positions were checked against the satellite map so each pin sits
on the water or its bank, and markers are scaled down (32% bitmap) so
the three Tasik Varsiti points stay distinguishable at campus zoom.

## Using the map

- Tap a marker to open the point detail: latest score, observation
  history and photo history.
- The map centres on the average position of the points shown; panning
  and zooming are kept when the screen recomposes.
- The Points list below the map can be filtered by band
  (All / Good / Moderate / Poor), which is the quickest way to list
  every red point before a field round.
