// Regenerate the offline country geometry from Natural Earth 50m Admin 0 GeoJSON.
// node scripts/build-world-boundaries.cjs input.geojson app/src/main/assets/world_countries.json
const fs = require('fs');

const [sourcePath, outputPath] = process.argv.slice(2);
if (!sourcePath || !outputPath) {
  throw new Error('Expected source GeoJSON path and output JSON path');
}

const source = JSON.parse(fs.readFileSync(sourcePath, 'utf8'));
const toleranceSquared = 0.1 * 0.1;
const rounded = (point) => point.map(value => Math.round(value * 100) / 100);

function distanceSquared(point, start, end) {
  const dx = end[0] - start[0];
  const dy = end[1] - start[1];
  if (dx === 0 && dy === 0) {
    return (point[0] - start[0]) ** 2 + (point[1] - start[1]) ** 2;
  }
  const t = Math.max(0, Math.min(1,
    ((point[0] - start[0]) * dx + (point[1] - start[1]) * dy) / (dx * dx + dy * dy)));
  return (point[0] - start[0] - t * dx) ** 2 +
    (point[1] - start[1] - t * dy) ** 2;
}

function simplifyLine(points) {
  if (points.length <= 2) return points;
  let farthest = 0;
  let distance = 0;
  for (let index = 1; index < points.length - 1; index++) {
    const next = distanceSquared(points[index], points[0], points[points.length - 1]);
    if (next > distance) { distance = next; farthest = index; }
  }
  if (distance <= toleranceSquared) return [points[0], points[points.length - 1]];
  return simplifyLine(points.slice(0, farthest + 1)).slice(0, -1)
    .concat(simplifyLine(points.slice(farthest)));
}

function simplifyRing(raw) {
  const points = raw.slice(0, -1);
  if (points.length < 4) return raw.map(rounded);
  const origin = points[0];
  let split = 1;
  let maxDistance = 0;
  for (let index = 1; index < points.length; index++) {
    const distance = (points[index][0] - origin[0]) ** 2 +
      (points[index][1] - origin[1]) ** 2;
    if (distance > maxDistance) { maxDistance = distance; split = index; }
  }
  const ring = simplifyLine(points.slice(0, split + 1)).slice(0, -1)
    .concat(simplifyLine(points.slice(split).concat([origin]))).map(rounded);
  return ring.length >= 4 ? ring : raw.map(rounded);
}

const countries = source.features.map(feature => {
  const properties = feature.properties;
  const code = [properties.ISO_A2, properties.ISO_A2_EH]
    .find(value => /^[A-Z]{2}$/.test(value)) || '';
  const polygons = feature.geometry.type === 'Polygon'
    ? [feature.geometry.coordinates] : feature.geometry.coordinates;
  return {
    code,
    name: properties.NAME,
    polygons: polygons.map(polygon => polygon.map(simplifyRing))
  };
});

fs.mkdirSync(require('path').dirname(outputPath), { recursive: true });
fs.writeFileSync(outputPath, JSON.stringify(countries));
const pointCount = countries.reduce((total, country) => total + country.polygons.reduce(
  (count, polygon) => count + polygon.reduce((sum, ring) => sum + ring.length, 0), 0), 0);
console.log(`${countries.length} countries, ${pointCount} points, ${fs.statSync(outputPath).size} bytes`);
