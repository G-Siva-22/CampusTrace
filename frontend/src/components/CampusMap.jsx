import { useEffect, useRef } from 'react'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

const campusCenter = [12.9716, 77.5946]

const knownLocations = [
  ['library', [12.9723, 77.5942]],
  ['computer lab', [12.971, 77.5951]],
  ['canteen', [12.9706, 77.5938]],
  ['auditorium', [12.972, 77.596]],
  ['sports', [12.9698, 77.5955]],
  ['room 204', [12.9714, 77.5932]],
]

function coordinatesFor(locationName, index) {
  const normalized = locationName.toLowerCase()
  const match = knownLocations.find(([name]) => normalized.includes(name))
  if (match) {
    return match[1]
  }
  return [campusCenter[0] + index * 0.00025, campusCenter[1] - index * 0.0002]
}

export default function CampusMap({ reports }) {
  const mapRef = useRef(null)
  const hostRef = useRef(null)
  const layerRef = useRef(null)

  useEffect(() => {
    if (!hostRef.current || mapRef.current) {
      return
    }
    mapRef.current = L.map(hostRef.current, { scrollWheelZoom: false }).setView(campusCenter, 16)
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap contributors',
    }).addTo(mapRef.current)
    layerRef.current = L.layerGroup().addTo(mapRef.current)
  }, [])

  useEffect(() => {
    if (!layerRef.current) {
      return
    }
    layerRef.current.clearLayers()
    reports.forEach((report, index) => {
      const marker = L.marker(coordinatesFor(report.locationName, index))
      marker.bindPopup(`<strong>${report.title}</strong><br>${report.type} · ${report.locationName}`)
      marker.addTo(layerRef.current)
    })
  }, [reports])

  return <div ref={hostRef} className="h-80 overflow-hidden rounded-xl border border-slate-200" />
}
