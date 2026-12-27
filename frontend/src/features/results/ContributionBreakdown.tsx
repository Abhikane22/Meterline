import { Bar, BarChart, CartesianGrid, Cell, ReferenceLine, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { Optimization } from '../../types/api';
import { currency } from '../../lib/format';

const colors = ['#8b7cff', '#50d6c2', '#f3b95f', '#4ed6a2'];

export function ContributionBreakdown({ optimization }: { optimization: Optimization }) {
  const contributions = [
    { name: 'Routing', value: optimization.routingSavings, applied: optimization.routingApplied },
    { name: 'Prompt caching', value: optimization.cachingSavings, applied: optimization.cachingApplied },
    { name: 'Batch processing', value: optimization.batchSavings, applied: optimization.batchApplied },
    { name: 'Committed capacity', value: optimization.committedCapacitySavings, applied: optimization.committedCapacityApplied },
  ];
  const hasChange = contributions.some(item => item.value !== 0);

  return <div className="contribution-breakdown" role="img" aria-label="Optimization contribution values in US dollars. Negative values increase estimated cost.">
    {hasChange ? <div className="contribution-bars">
      <ResponsiveContainer width="100%" height="100%">
        <BarChart data={contributions} layout="vertical" margin={{ top: 3, right: 48, bottom: 2, left: 4 }}>
          <CartesianGrid stroke="#ffffff0b" horizontal={false} />
          <XAxis type="number" tickFormatter={value => currency(Number(value), 0)} stroke="#788398" tickLine={false} axisLine={false} />
          <YAxis type="category" dataKey="name" width={112} stroke="#a5afbf" tickLine={false} axisLine={false} tick={{ fontSize: 9 }} />
          <ReferenceLine x={0} stroke="#8893a5" />
          <Tooltip contentStyle={{ background: '#121823', border: '1px solid #303b4d', borderRadius: 8, color: '#e8ebf2' }} formatter={value => [currency(Number(value)), 'Contribution']} />
          <Bar dataKey="value" name="Savings contribution" minPointSize={2} radius={[3, 3, 3, 3]}>
            {contributions.map((item, index) => <Cell key={item.name} fill={item.value < 0 ? '#e9b458' : colors[index]} />)}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div> : <div className="chart-empty contribution-zero"><Layers3Icon /><b>No savings contribution reported</b><span>All returned contribution values are zero for this workload.</span></div>}
    <div className="contribution-legend">
      {contributions.map((item, index) => <div key={item.name}>
        <i style={{ background: item.value < 0 ? '#e9b458' : colors[index] }} />
        <span>{item.name}</span>
        <b className={item.value < 0 ? 'amber-text' : item.value > 0 ? 'green-text' : undefined}>{currency(item.value)}</b>
        <small>{item.applied ? item.value < 0 ? 'Increased estimated cost' : 'Applied' : 'Not applied'}</small>
      </div>)}
    </div>
  </div>;
}

function Layers3Icon() {
  return <span aria-hidden="true" className="contribution-zero-mark">0</span>;
}
