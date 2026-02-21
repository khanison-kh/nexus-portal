export interface SubgroupItem {
  label: string;
  subgroups: string[];
}

export interface YearGroup {
  label: string;
  groups: SubgroupItem[];
}

export function getYearLabel(code: string): string {
  if (
    code.startsWith('BUT3') ||
    code.startsWith('LP') ||
    code.includes('RA') ||
    code.includes('AGED') ||
    code.includes('DACS')
  )
    return '3ème année';
  if (code.includes('S1') || code.includes('S2')) return '1ère année';
  if (code.includes('S3') || code.includes('S4') || code.includes('ASPE')) return '2ème année';
  return 'Autre';
}

function groupCodesByBase(yearCodes: string[]): SubgroupItem[] {
  const baseGroups = yearCodes.reduce(
    (acc, code) => {
      const base = code.replace(/[AB]$/, '');
      acc[base] = acc[base] || [];
      acc[base].push(code);
      return acc;
    },
    {} as Record<string, string[]>,
  );

  return Object.values(baseGroups)
    .map((subgroups) => ({
      label: subgroups.length > 1 ? subgroups[0].replace(/[AB]$/, '') : subgroups[0],
      subgroups: subgroups.sort(),
    }))
    .sort((a, b) => a.label.localeCompare(b.label));
}

export function buildYearGroups(codes: string[], searchTerm: string): YearGroup[] {
  const term = searchTerm.trim().toLowerCase();
  const filtered = term ? codes.filter((c) => c.toLowerCase().includes(term)) : codes;

  if (filtered.length === 0) return [];

  const buckets = filtered.reduce(
    (acc, code) => {
      const year = getYearLabel(code);
      acc[year] = acc[year] || [];
      acc[year].push(code);
      return acc;
    },
    {} as Record<string, string[]>,
  );

  const order = ['1ère année', '2ème année', '3ème année', 'Autre'];

  return order
    .filter((year) => buckets[year])
    .map((year) => ({
      label: year,
      groups: groupCodesByBase(buckets[year]),
    }));
}
