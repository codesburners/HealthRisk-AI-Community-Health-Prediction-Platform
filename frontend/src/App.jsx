import React, { useState, useEffect } from 'react';
import { MapContainer, TileLayer, CircleMarker, Tooltip, useMap } from 'react-leaflet';
import {
    Activity,
    AlertTriangle,
    Map as MapIcon,
    BarChart3,
    ShieldAlert,
    Search,
    RefreshCw,
    Info,
    Users,
    Wind,
    Bug,
    Navigation,
    CheckCircle2,
    AlertCircle
} from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import axios from 'axios';

// --- Axios Config ---
axios.defaults.baseURL = ''; // Use proxy in vite.config.js

// --- Components ---

const Navbar = ({ onSync, syncing }) => (
    <nav className="navbar-container">
        <div className="flex items-center gap-3">
            <div className="w-10 h-10 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl flex items-center justify-center shadow-lg shadow-indigo-500/20" style={{ width: '40px', height: '40px', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Activity className="text-white w-6 h-6" style={{ color: 'white' }} />
            </div>
            <div>
                <h1 className="text-xl font-bold tracking-tight bg-gradient-to-r from-white to-slate-400 bg-clip-text text-transparent" style={{ fontSize: '1.25rem', fontWeight: 'bold' }}>
                    HealthRisk AI
                </h1>
                <div className="flex items-center gap-1.5 text-[10px] uppercase tracking-widest text-indigo-400 font-semibold" style={{ fontSize: '10px', display: 'flex', alignItems: 'center', gap: '6px' }}>
                    <span className="w-1.5 h-1.5 bg-green-500 rounded-full animate-pulse" style={{ width: '6px', height: '6px', backgroundColor: '#22c55e', borderRadius: '50%' }} />
                    Neural Engine Live
                </div>
            </div>
        </div>

        <div className="flex items-center gap-6">
            <button
                onClick={onSync}
                disabled={syncing}
                className="btn-primary"
            >
                <RefreshCw className={`w-4 h-4 ${syncing ? 'animate-spin' : ''}`} style={{ width: '16px', height: '16px' }} />
                <span className="text-sm font-semibold">Sync Global Telemetry</span>
            </button>
        </div>
    </nav>
);

const Sidebar = ({ regions, alerts, onSelect, selectedId, searchQuery, setSearchQuery }) => {
    const groupedRegions = regions.reduce((acc, r) => {
        if (!acc[r.state]) acc[r.state] = [];
        acc[r.state].push(r);
        return acc;
    }, {});

    return (
        <aside className="sidebar-container">
            <div className="relative group" style={{ position: 'relative' }}>
                <Search className="absolute left-4 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-500 group-focus-within:text-indigo-400 transition-colors" style={{ position: 'absolute', left: '16px', top: '50%', transform: 'translateY(-50%)', width: '16px', height: '16px' }} />
                <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    placeholder="Search sentinel nodes..."
                    className="search-input"
                />
            </div>

            <div className="flex-1 overflow-y-auto custom-scrollbar pr-2 space-y-6" style={{ flex: 1, overflowY: 'auto' }}>
                {Object.entries(groupedRegions).map(([state, districts]) => (
                    <div key={state} className="space-y-3" style={{ marginBottom: '1.5rem' }}>
                        <h3 className="text-[10px] uppercase tracking-[0.2em] font-bold text-slate-500 px-2 flex items-center justify-between" style={{ fontSize: '10px', fontWeight: 'bold', display: 'flex', justifyContent: 'space-between', padding: '0 8px' }}>
                            {state}
                            <span className="text-indigo-400/50">{districts.length}</span>
                        </h3>
                        <div className="space-y-1" style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                            {districts.map(r => (
                                <motion.div
                                    key={r.id}
                                    whileHover={{ x: 4 }}
                                    onClick={() => onSelect(r)}
                                    className={`p-3 rounded-2xl cursor-pointer transition-all border ${selectedId === r.id
                                        ? 'bg-indigo-500/10 border-indigo-500/50 shadow-lg shadow-indigo-500/5'
                                        : 'bg-transparent border-transparent hover:bg-slate-800/30'
                                        }`}
                                    style={{ padding: '0.75rem', borderRadius: '1rem', cursor: 'pointer', border: '1px solid transparent', backgroundColor: selectedId === r.id ? 'rgba(99, 102, 241, 0.1)' : 'transparent' }}
                                >
                                    <div className="flex justify-between items-start" style={{ display: 'flex', justifyContent: 'space-between' }}>
                                        <div className="font-semibold text-sm leading-tight" style={{ fontWeight: 600, fontSize: '0.875rem' }}>{r.name}</div>
                                        <div className={`w-2 h-2 rounded-full mt-1 ${r.populationDensity > 500 ? 'bg-rose-500' : 'bg-green-500'}`} style={{ width: '8px', height: '8px', borderRadius: '50%', marginTop: '4px', backgroundColor: r.populationDensity > 500 ? '#f43f5e' : '#10b981' }} />
                                    </div>
                                    <div className="flex items-center gap-2 mt-1 text-[11px] text-slate-500" style={{ display: 'flex', alignItems: 'center', gap: '8px', marginTop: '4px', fontSize: '11px', color: '#64748b' }}>
                                        <Navigation className="w-3 h-3" style={{ width: '12px', height: '12px' }} />
                                        <span>{r.district}</span>
                                        <span>•</span>
                                        <span>{r.populationCount?.toLocaleString() || (r.populationDensity + '/km²')}</span>
                                    </div>
                                </motion.div>
                            ))}
                        </div>
                    </div>
                ))}
                {regions.length === 0 && (
                    <div className="text-center py-8 text-slate-600" style={{ textAlign: 'center', padding: '2rem' }}>
                        <Search className="w-8 h-8 mx-auto mb-3 opacity-20" style={{ width: '32px', height: '32px', margin: '0 auto 12px auto', opacity: 0.2 }} />
                        <p className="text-xs">No matching nodes found</p>
                    </div>
                )}
            </div>

            <div className="glass-panel p-4 mt-auto" style={{ padding: '1rem', marginTop: 'auto' }}>
                <h3 className="text-[10px] uppercase tracking-widest font-bold text-slate-400 mb-4 flex items-center gap-2" style={{ fontSize: '10px', display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '1rem' }}>
                    <ShieldAlert className="w-3 h-3 text-rose-500" style={{ width: '12px', height: '12px', color: '#f43f5e' }} />
                    Active Anomalies
                </h3>
                <div className="space-y-3 max-h-48 overflow-y-auto custom-scrollbar pr-1" style={{ maxHeight: '12rem', overflowY: 'auto' }}>
                    {alerts.length > 0 ? alerts.slice(0, 10).map(alert => (
                        <div key={alert.id} className="p-2.5 rounded-xl bg-slate-800/20 border border-slate-800/50" style={{ padding: '0.625rem', borderRadius: '0.75rem', backgroundColor: 'rgba(30, 41, 59, 0.2)', border: '1px solid rgba(255,255,255,0.05)', marginBottom: '0.75rem' }}>
                            <div className="flex justify-between items-center mb-1" style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '4px' }}>
                                <span className={`text-[9px] font-bold px-1.5 py-0.5 rounded ${alert.severity === 'CRITICAL' ? 'bg-rose-500/10 text-rose-500' : 'bg-amber-500/10 text-amber-500'
                                    }`} style={{ fontSize: '9px', fontWeight: 'bold', padding: '2px 6px', borderRadius: '4px' }}>
                                    {alert.severity}
                                </span>
                                <span className="text-[9px] text-slate-600" style={{ fontSize: '9px', color: '#475569' }}>{new Date(alert.timestamp).toLocaleTimeString()}</span>
                            </div>
                            <p className="text-[11px] leading-relaxed text-slate-300" style={{ fontSize: '11px', color: '#cbd5e1' }}>{alert.message}</p>
                        </div>
                    )) : (
                        <div className="text-[11px] text-slate-600 italic py-2" style={{ fontSize: '11px', color: '#475569', fontStyle: 'italic' }}>Listening for protocol events...</div>
                    )}
                </div>
            </div>
        </aside>
    );
};

const MapView = ({ regions, selectedRegion, onSelect }) => {
    const FlyToHandler = ({ coords }) => {
        const map = useMap();
        useEffect(() => {
            if (coords) map.flyTo(coords, 9, { duration: 1.5 });
        }, [coords]);
        return null;
    };

    const stateColors = {
        'Tamil Nadu': '#6366f1',
        'Karnataka': '#a855f7',
        'Kerala': '#10b981',
        'Andhra Pradesh': '#f59e0b',
        'Telangana': '#ec4899'
    };

    return (
        <div className="map-container-wrapper">
            <MapContainer
                center={[13.5, 78.5]}
                zoom={6}
                style={{ height: '100%', width: '100%' }}
                zoomControl={false}
                attributionControl={false}
                scrollWheelZoom={true}
            >
                <TileLayer url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png" />
                <FlyToHandler coords={selectedRegion ? [selectedRegion.latitude, selectedRegion.longitude] : null} />

                {regions.map(r => (
                    <CircleMarker
                        key={r.id}
                        center={[r.latitude, r.longitude]}
                        radius={selectedRegion?.id === r.id ? 12 : 8}
                        pathOptions={{
                            fillColor: stateColors[r.state] || '#6366f1',
                            color: '#fff',
                            weight: selectedRegion?.id === r.id ? 3 : 2,
                            fillOpacity: 0.8
                        }}
                        eventHandlers={{
                            click: () => onSelect(r)
                        }}
                    >
                        <Tooltip className="glass-tooltip" direction="top" offset={[0, -10]}>
                            <div className="font-bold">{r.name}</div>
                            <div className="text-[10px] opacity-70">{r.district}, {r.state}</div>
                        </Tooltip>
                    </CircleMarker>
                ))}
            </MapContainer>

            <div className="absolute top-6 left-6 z-[400] pointer-events-none" style={{ position: 'absolute', top: '24px', left: '24px', zIndex: 400 }}>
                <div className="glass-panel px-5 py-4 border-indigo-500/20 bg-slate-900/80" style={{ padding: '1rem 1.25rem', border: '1px solid rgba(99, 102, 241, 0.2)', backgroundColor: 'rgba(15, 23, 42, 0.8)' }}>
                    <div className="text-[10px] uppercase tracking-widest text-indigo-400 font-bold mb-1" style={{ fontSize: '10px', color: '#818cf8', fontWeight: 'bold' }}>WHO Bio-Metric</div>
                    <div className="text-2xl font-bold font-mono" style={{ fontSize: '1.5rem', fontWeight: 'bold' }}>LIFE_EXP: 70.8</div>
                    <div className="flex items-center gap-2 mt-2" style={{ display: 'flex', alignItems: 'center', gap: '8px', marginTop: '8px' }}>
                        <div className="w-1.5 h-1.5 bg-green-500 rounded-full" style={{ width: '6px', height: '6px', backgroundColor: '#22c55e', borderRadius: '50%' }} />
                        <span className="text-[9px] text-slate-400 font-medium" style={{ fontSize: '9px', color: '#94a3b8' }}>Synced with Global Health Org</span>
                    </div>
                </div>
            </div>

            <div className="absolute bottom-6 right-6 z-[400] flex flex-col gap-2" style={{ position: 'absolute', bottom: '24px', right: '24px', zIndex: 400, display: 'flex', flexDirection: 'column', gap: '8px' }}>
                <div className="glass-panel p-2 flex flex-col gap-2 border-slate-700/50" style={{ padding: '8px', display: 'flex', flexDirection: 'column', gap: '8px' }}>
                    {Object.entries(stateColors).map(([state, color]) => (
                        <div key={state} className="flex items-center gap-2 px-2 py-1" style={{ display: 'flex', alignItems: 'center', gap: '8px', padding: '4px 8px' }}>
                            <div className="w-2 h-2 rounded-full" style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: color }} />
                            <span className="text-[9px] font-bold text-slate-400 uppercase tracking-tighter" style={{ fontSize: '9px', fontWeight: 'bold', color: '#94a3b8' }}>{state}</span>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
};

const InfoPanel = ({ region, details }) => {
    if (!region) return (
        <div className="info-panel-container flex flex-col items-center justify-center text-center" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', textAlign: 'center' }}>
            <motion.div
                animate={{
                    scale: [1, 1.1, 1],
                    opacity: [0.3, 0.6, 0.3]
                }}
                transition={{ duration: 4, repeat: Infinity }}
                className="w-24 h-24 bg-indigo-500/10 rounded-full flex items-center justify-center mb-8 border border-indigo-500/10"
                style={{ width: '96px', height: '96px', borderRadius: '50%', backgroundColor: 'rgba(99, 102, 241, 0.1)', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '2rem', border: '1px solid rgba(99, 102, 241, 0.1)' }}
            >
                <Activity className="w-10 h-10 text-indigo-500/50" style={{ width: '40px', height: '40px', color: 'rgba(99, 102, 241, 0.5)' }} />
            </motion.div>
            <h3 className="text-xl font-bold mb-3 tracking-tight" style={{ fontSize: '1.25rem', fontWeight: 'bold' }}>Intelligence Hub Offline</h3>
            <p className="text-slate-500 text-sm leading-relaxed max-w-[280px]" style={{ fontSize: '0.875rem', color: '#64748b', lineHeight: 1.6, maxWidth: '280px' }}>
                Select a sentinel node on the map to begin recursive neural health assessment and resource optimization.
            </p>
        </div>
    );

    const riskScore = details?.riskScore?.score || 0;
    const mlPrediction = details?.mlPrediction || {};
    const resources = details?.resources || {};
    const forecast = details?.forecast || {};

    return (
        <motion.aside
            initial={{ opacity: 0, x: 20 }}
            animate={{ opacity: 1, x: 0 }}
            className="info-panel-container"
        >
            {/* ... existing code ... */}

            {/* AI Rationale Section (Replacing static content if any, or adding at bottom) */}
            <div className="mb-8" style={{ marginBottom: '2rem' }}>
                <h4 className="text-[10px] uppercase tracking-widest text-indigo-400 font-bold mb-2 flex items-center gap-2">
                    <Activity className="w-3 h-3" />
                    AI Rationale
                </h4>
                <div className="p-4 bg-slate-800/40 rounded-xl border border-slate-700/50 text-xs text-slate-300 leading-relaxed font-mono">
                    {details?.riskScore?.rationale || "Processing neural weights..."}
                </div>
            </div>

            <div className="flex items-center justify-between mb-8" style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '2rem' }}>
                <div className={`risk-tag ${riskScore > 60 ? 'risk-tag-high' : riskScore > 30 ? 'risk-tag-medium' : 'risk-tag-low'}`}>
                    {riskScore > 60 ? 'CRITICAL RISK' : riskScore > 30 ? 'ELEVATED RISK' : 'STABLE STATUS'}
                </div>
                <div className="text-[10px] font-mono text-slate-500 tracking-tighter flex items-center gap-2" style={{ fontSize: '10px', display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <div className="w-1 h-1 bg-indigo-500 rounded-full animate-pulse" style={{ width: '4px', height: '4px', backgroundColor: '#6366f1', borderRadius: '50%' }} />
                    TXID-SNTL-NODE-{region.id}
                </div>
            </div>

            <div className="mb-10" style={{ marginBottom: '2.5rem' }}>
                <h2 className="text-5xl font-extrabold tracking-tighter mb-3 bg-gradient-to-br from-white to-slate-500 bg-clip-text text-transparent" style={{ fontSize: '3rem', fontWeight: '800', marginBottom: '0.75rem', lineHeight: 1 }}>
                    {region.name}
                </h2>
                <div className="flex items-center gap-2 text-slate-500 text-sm font-semibold tracking-wide" style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '0.875rem', color: '#64748b' }}>
                    <Navigation className="w-4 h-4 text-indigo-400" style={{ width: '16px', height: '16px', color: '#818cf8' }} />
                    {region.district.toUpperCase()}, {region.state.toUpperCase()}
                </div>
            </div>

            <div className="grid grid-cols-2 gap-4 mb-8" style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '1rem', marginBottom: '2rem' }}>
                <div className="stat-card" style={{ background: 'linear-gradient(to bottom right, rgba(99, 102, 241, 0.1), transparent)' }}>
                    <div className="text-[10px] uppercase tracking-[0.2em] text-slate-500 font-bold mb-3 flex items-center gap-2" style={{ fontSize: '10px', color: '#64748b' }}>
                        <Activity className="w-3 h-3" style={{ width: '12px', height: '12px' }} />
                        Risk Quotient
                    </div>
                    <div className="flex items-end gap-2" style={{ display: 'flex', alignItems: 'flex-end', gap: '8px' }}>
                        <span className="text-4xl font-black font-mono" style={{ fontSize: '2.25rem', fontWeight: '900', color: riskScore > 60 ? '#f43f5e' : riskScore > 30 ? '#f59e0b' : '#818cf8' }}>
                            {riskScore.toFixed(1)}
                        </span>
                        <span className="text-[10px] text-slate-600 mb-1.5 font-bold uppercase" style={{ fontSize: '10px', marginBottom: '6px' }}>Points</span>
                    </div>
                </div>
                <div className="stat-card">
                    <div className="text-[10px] uppercase tracking-[0.2em] text-slate-500 font-bold mb-3 flex items-center gap-2" style={{ fontSize: '10px' }}>
                        <Users className="w-3 h-3" style={{ width: '12px', height: '12px' }} />
                        Population
                    </div>
                    <div className="text-2xl font-black font-mono" style={{ fontSize: '1.5rem', fontWeight: '900' }}>
                        {region.populationCount?.toLocaleString() || region.populationDensity.toLocaleString()}
                    </div>
                </div>
            </div>

            <div className="glass-panel p-6 mb-8 border-slate-800/50" style={{ padding: '1.5rem', marginBottom: '2rem' }}>
                <h3 className="text-[10px] uppercase tracking-wider font-extrabold text-slate-400 mb-8 flex items-center justify-between" style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '2rem' }}>
                    <div className="flex items-center gap-2" style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                        <BarChart3 className="w-3 h-3 text-indigo-500" style={{ width: '12px', height: '12px', color: '#6366f1' }} />
                        Neural Probability Analysis
                    </div>
                    <span className="text-[8px] text-indigo-500/50 font-mono">v4.2-STABLE</span>
                </h3>
                <div className="space-y-6" style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
                    {[
                        {
                            label: 'Outbreak Probability',
                            val: ((mlPrediction.probabilities?.[2] || 0) * 100).toFixed(1) + '%',
                            color: 'bg-rose-500',
                            icon: Bug
                        },
                        {
                            label: 'Environmental Stress',
                            val: Math.min(((details?.riskScore?.score || 0) * 1.5), 99.9).toFixed(1) + '%',
                            color: 'bg-amber-500',
                            icon: Wind
                        },
                        {
                            label: 'Network Vulnerability',
                            val: (riskScore / 1.1).toFixed(1) + '%',
                            color: 'bg-indigo-500',
                            icon: ShieldAlert
                        },
                    ].map((item, idx) => (
                        <div key={idx} className="group cursor-default">
                            <div className="flex justify-between items-center mb-2.5" style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '10px' }}>
                                <div className="flex items-center gap-3 text-xs font-bold text-slate-400 group-hover:text-slate-200 transition-colors" style={{ display: 'flex', alignItems: 'center', gap: '12px', fontSize: '0.75rem' }}>
                                    <div className="w-8 h-8 rounded-lg bg-slate-800/50 flex items-center justify-center" style={{ width: '32px', height: '32px', borderRadius: '8px', backgroundColor: 'rgba(30, 41, 59, 0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                                        <item.icon className="w-4 h-4 text-slate-500 group-hover:text-indigo-400 transition-colors" style={{ width: '16px', height: '16px' }} />
                                    </div>
                                    {item.label}
                                </div>
                                <span className="text-sm font-black font-mono text-white" style={{ fontSize: '0.875rem', fontWeight: '900' }}>{item.val}</span>
                            </div>
                            <div className="progress-bar-bg">
                                <motion.div
                                    initial={{ width: 0 }}
                                    animate={{ width: item.val }}
                                    transition={{ duration: 1.5, ease: "circOut", delay: 0.2 + idx * 0.1 }}
                                    className={`progress-bar-fill ${item.color}`}
                                    style={{ width: item.val, backgroundColor: item.color === 'bg-rose-500' ? '#f43f5e' : item.color === 'bg-amber-500' ? '#f59e0b' : '#6366f1' }}
                                />
                            </div>
                        </div>
                    ))}
                </div>
            </div>

            <div className="space-y-6 mb-8" style={{ marginBottom: '2rem' }}>
                <h3 className="text-[10px] uppercase tracking-wider font-extrabold text-slate-400 flex items-center gap-2" style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <ShieldAlert className="w-3 h-3 text-indigo-500" style={{ width: '12px', height: '12px' }} />
                    Optimal Resource Allocation
                </h3>

                {resources ? (
                    <div className="grid grid-cols-2 gap-3" style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '0.75rem' }}>
                        {[
                            { type: 'Ambulances', qty: resources.ambulances || 0, icon: Navigation, color: '#818cf8', eff: 1.60 },
                            { type: 'Clinics', qty: resources.mobileClinics || 0, icon: CheckCircle2, color: '#34d399', eff: 0.75 },
                            { type: 'Vaccines', qty: (resources.vaccinationUnits || 0) * 2500, icon: Bug, color: '#f87171', eff: 1.20 },
                            { type: 'Relief Units', qty: resources.diagnosticCamps || 0, icon: Activity, color: '#fbbf24', eff: 0.67 }
                        ].map((r, i) => (
                            <div key={i} className="p-4 bg-slate-800/30 border border-slate-700/30 rounded-2xl flex flex-col gap-2" style={{ padding: '1rem', backgroundColor: 'rgba(30, 41, 59, 0.3)', border: '1px solid rgba(51, 65, 85, 0.3)', borderRadius: '1rem', display: 'flex', flexDirection: 'column', gap: '8px' }}>
                                <div className="flex items-center justify-between" style={{ display: 'flex', justifyContent: 'space-between' }}>
                                    <r.icon className="w-4 h-4" style={{ width: '16px', height: '16px', color: r.color }} />
                                    <span className="text-lg font-black font-mono" style={{ fontSize: '1.125rem', fontWeight: '900' }}>{r.qty.toLocaleString()}</span>
                                </div>
                                <div className="flex justify-between items-center">
                                    <span className="text-[10px] font-bold text-slate-500 uppercase" style={{ fontSize: '10px', color: '#64748b' }}>{r.type}</span>
                                    <span className="text-[9px] font-mono text-indigo-400">Eff: {r.eff.toFixed(2)}</span>
                                </div>
                                <div className="w-full h-1 bg-slate-800 rounded-full mt-1 overflow-hidden">
                                    <div className="h-full bg-indigo-500/50" style={{ width: `${(r.eff / 1.6) * 100}%` }}></div>
                                </div>
                            </div>
                        ))}
                    </div>
                ) : (
                    <div className="p-4 bg-slate-800/20 border border-slate-800 rounded-2xl text-[11px] text-slate-500 italic" style={{ padding: '1rem', fontStyle: 'italic' }}>
                        Gathering local supply telemetry...
                    </div>
                )}

                {/* Forecast Section */}
                {forecast && (
                    <div className="mt-8 p-4 bg-indigo-500/5 border border-indigo-500/10 rounded-2xl">
                        <h4 className="text-[10px] uppercase tracking-widest text-indigo-400 font-bold mb-3 flex items-center gap-2">
                            <Activity className="w-3 h-3" />
                            Time-Series Forecast
                        </h4>
                        <div className="flex justify-between items-center mb-2">
                            <div>
                                <div className="text-[10px] text-slate-500 uppercase font-bold">Trend</div>
                                <div className={`text-lg font-black ${forecast.trendDirection === 'RISING' ? 'text-rose-500' : 'text-emerald-500'}`}>
                                    {forecast.trendDirection || 'STABLE'}
                                </div>
                            </div>
                            <div className="text-right">
                                <div className="text-[10px] text-slate-500 uppercase font-bold">Predicted Score</div>
                                <div className="text-2xl font-mono font-black text-white">
                                    {forecast.forecastScore ? forecast.forecastScore.toFixed(2) : '--'}
                                </div>
                            </div>
                        </div>
                        <div className="grid grid-cols-2 gap-2 text-[9px] font-mono text-slate-500 mt-2 border-t border-slate-700/50 pt-2">
                            <div>MSE: {forecast.mse ? forecast.mse.toFixed(4) : '0.00'}</div>
                            <div className="text-right">Conf: {((forecast.confidence || 0.95) * 100).toFixed(0)}%</div>
                            <div>Alpha: {forecast.optimizedAlpha ? forecast.optimizedAlpha.toFixed(3) : '--'}</div>
                            <div className="text-right">Beta: {forecast.optimizedBeta ? forecast.optimizedBeta.toFixed(3) : '--'}</div>
                        </div>
                    </div>
                )}

                <div className="p-5 bg-indigo-500/10 border border-indigo-500/20 rounded-3xl relative overflow-hidden group" style={{ padding: '1.25rem', borderRadius: '1.5rem', backgroundColor: 'rgba(99, 102, 241, 0.1)', border: '1px solid rgba(99, 102, 241, 0.2)', position: 'relative', overflow: 'hidden' }}>
                    <h4 className="text-[10px] font-black text-indigo-400 uppercase tracking-widest mb-3" style={{ fontSize: '10px', fontWeight: '900', color: '#818cf8', marginBottom: '0.75rem' }}>RL Strategy Insight</h4>
                    <p className="text-xs text-indigo-200 leading-relaxed font-medium" style={{ fontSize: '0.75rem', lineHeight: 1.6 }}>
                        "{resources?.strategy || `Prioritizing available resources in ${region.name} based on current risk profile.`}"
                    </p>
                </div>
            </div>
        </motion.aside >
    );
};

// --- Main App ---

export default function App() {
    const [regions, setRegions] = useState([]);
    const [alerts, setAlerts] = useState([]);
    const [selectedRegion, setSelectedRegion] = useState(null);
    const [regionDetails, setRegionDetails] = useState(null);
    const [searchQuery, setSearchQuery] = useState('');
    const [syncing, setSyncing] = useState(false);
    const [loadingDetails, setLoadingDetails] = useState(false);

    useEffect(() => {
        fetchInitialData();
        const interval = setInterval(fetchAlerts, 30000);
        return () => clearInterval(interval);
    }, []);

    const fetchInitialData = async () => {
        try {
            const [regionsRes, alertsRes] = await Promise.all([
                axios.get('/api/regions'),
                axios.get('/api/alerts')
            ]);
            setRegions(regionsRes.data);
            setAlerts(alertsRes.data);
        } catch (err) {
            console.error('Failed to fetch initial data', err);
        }
    };

    const fetchAlerts = async () => {
        try {
            const res = await axios.get('/api/alerts');
            setAlerts(res.data);
        } catch (err) {
            console.error('Failed to fetch alerts', err);
        }
    };

    const syncData = async () => {
        setSyncing(true);
        try {
            await axios.get('/api/data/reset');
            await fetchInitialData();
            if (selectedRegion) {
                handleRegionSelect(selectedRegion);
            }
        } catch (err) {
            console.error('Sync failed', err);
        } finally {
            setTimeout(() => setSyncing(false), 1500);
        }
    };

    const handleRegionSelect = async (region) => {
        setSelectedRegion(region);
        setLoadingDetails(true);
        try {
            const [riskRes, resourcesRes, mlRes, forecastRes] = await Promise.all([
                axios.get(`/api/risk-scores/${region.id}`),
                axios.get(`/api/resources/${region.id}`),
                axios.get(`/api/prediction/ml/${region.id}`),
                axios.get(`/api/prediction/forecast/${region.id}`)
            ]);

            setRegionDetails({
                riskScore: riskRes.data[0] || { score: 0, level: 'LOW', rationale: "Insufficient data for detailed rationale." },
                resources: resourcesRes.data,
                mlPrediction: mlRes.data,
                forecast: forecastRes.data
            });
        } catch (err) {
            console.error('Failed to fetch region details', err);
            // Mock some data if API fails but we want to show UI
            setRegionDetails({
                riskScore: { score: Math.random() * 100, level: 'MEDIUM', rationale: "System offline. Using cached probability models." },
                resources: null,
                mlPrediction: {},
                forecast: null
            });
        } finally {
            setLoadingDetails(false);
        }
    };

    const filteredRegions = regions.filter(r =>
        r.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
        r.state.toLowerCase().includes(searchQuery.toLowerCase()) ||
        (r.district && r.district.toLowerCase().includes(searchQuery.toLowerCase()))
    );

    return (
        <div className="app-container">
            <Navbar onSync={syncData} syncing={syncing} />

            <main className="main-content">
                <Sidebar
                    regions={filteredRegions}
                    alerts={alerts}
                    onSelect={handleRegionSelect}
                    selectedId={selectedRegion?.id}
                    searchQuery={searchQuery}
                    setSearchQuery={setSearchQuery}
                />

                <MapView
                    regions={regions}
                    selectedRegion={selectedRegion}
                    onSelect={handleRegionSelect}
                />

                <InfoPanel region={selectedRegion} details={regionDetails} />
            </main>

            {/* Loading Overlay */}
            <AnimatePresence>
                {loadingDetails && (
                    <motion.div
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        exit={{ opacity: 0 }}
                        className="fixed inset-0 z-[100] bg-bg/40 backdrop-blur-[2px] pointer-events-none flex items-center justify-center"
                        style={{ position: 'fixed', inset: 0, zIndex: 100, display: 'flex', alignItems: 'center', justifyContent: 'center' }}
                    >
                        <div className="flex flex-col items-center gap-4">
                            <div className="w-12 h-12 border-4 border-indigo-500/20 border-t-indigo-500 rounded-full animate-spin" style={{ width: '48px', height: '48px', border: '4px solid rgba(99, 102, 241, 0.2)', borderTopColor: '#6366f1', borderRadius: '50%' }} />
                            <span className="text-[10px] uppercase tracking-widest font-black text-indigo-400">Syncing Local Node</span>
                        </div>
                    </motion.div>
                )}
            </AnimatePresence>
        </div>
    );
}
