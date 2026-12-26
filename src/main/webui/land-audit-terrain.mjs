// Schematic land cover patches, adapted from the standalone NLCD explorer.
// This is an illustration key only. Comparison results always come from LAND.
// Treat catalog and class identifiers as untrusted. Only a fixed scene name can
// reach the renderer, so its markup needs neither external assets nor user text.
const terrainImages = (() => {
  const corine = {
    111: 'city', 112: 'suburb', 121: 'industry', 122: 'roads', 123: 'port',
    124: 'airport', 131: 'quarry', 132: 'waste', 133: 'construction',
    141: 'park', 142: 'sport', 211: 'crops', 212: 'irrigated', 213: 'rice',
    221: 'vineyard', 222: 'orchard', 223: 'olive', 231: 'pasture',
    241: 'mixedCrops', 242: 'mosaic', 243: 'farmWood', 244: 'agroforestry',
    311: 'broadleaf', 312: 'conifer', 313: 'mixedForest', 321: 'grass',
    322: 'heath', 323: 'shrubs', 324: 'regrowth', 331: 'sand', 332: 'rock',
    333: 'sparse', 334: 'burn', 335: 'ice', 411: 'marsh', 412: 'peat',
    421: 'saltMarsh', 422: 'salines', 423: 'mudflat', 511: 'river',
    512: 'lake', 521: 'lagoon', 522: 'estuary', 523: 'sea'
  };
  const igbp = {
    1: 'conifer', 2: 'broadleaf', 3: 'larch', 4: 'deciduous', 5: 'mixedForest',
    6: 'shrubs', 7: 'openShrubs', 8: 'woodySavanna', 9: 'savanna', 10: 'grass',
    11: 'marsh', 12: 'crops', 13: 'city', 14: 'farmWood', 15: 'ice',
    16: 'barren', 17: 'lake'
  };
  const wc = {
    10: 'mixedForest', 20: 'shrubs', 30: 'grass', 40: 'crops', 50: 'city',
    60: 'sparse', 70: 'ice', 80: 'water', 90: 'marsh', 95: 'mangrove', 100: 'cryptogams'
  };
  const nlcd = {
    11: 'water', 12: 'ice', 21: 'openSpace', 22: 'suburb', 23: 'residential',
    24: 'city', 31: 'barren', 41: 'deciduous', 42: 'conifer', 43: 'mixedForest',
    51: 'dwarf', 52: 'shrubs', 71: 'grass', 72: 'sedge', 73: 'lichen', 74: 'moss',
    81: 'pasture', 82: 'crops', 90: 'wetWood', 95: 'marsh'
  };
  const requests = {
    Vegetation: 'regrowth', WoodyCover: 'woodySavanna', Trees: 'broadleaf',
    Shrubs: 'shrubs', HerbaceousCover: 'sedge', NaturalVegetation: 'savanna',
    ArtificialSurface: 'city', Structures: 'industry', SealedSurface: 'roads',
    Cropland: 'crops', ExposedMineral: 'barren', SnowOrIce: 'ice', SurfaceWater: 'water',
    WetGround: 'marsh', DominantTrees: 'mixedForest', TreesAtLeast10: 'woodySavanna',
    DenseTallTrees: 'conifer', BroadleavedTrees: 'broadleaf', ConiferTrees: 'conifer',
    NaturalShrubs: 'openShrubs', NaturalHerbs: 'grass', Graminoids: 'sedge',
    Cryptogams: 'cryptogams', SaltTolerantVegetation: 'saltMarsh',
    ResidentialSealing: 'residential', CropParcels: 'mosaic', PerennialCropParcels: 'orchard',
    LowVegetationMineral: 'sparse', PerennialSnowOrIce: 'ice', PersistentWaterBody: 'lake',
    WetHerbaceousCover: 'marsh', PermanentInundation: 'wetWood',
    TransportNetwork: 'roads', MaterialCut: 'quarry', WasteAccumulation: 'waste',
    ArtificialChange: 'construction', WoodyChange: 'regrowth', RecreationSite: 'sport',
    MixedCropParcel: 'mixedCrops', AgriculturalMosaic: 'mosaic', FarmAndNaturalMosaic: 'farmWood',
    TreesAboveFarms: 'agroforestry', Peat: 'peat', ImpoundedWater: 'salines',
    WaterChannel: 'river', BarrierEnclosedWater: 'lagoon', FloodExposureCycle: 'saltMarsh',
    TidalExposureCycle: 'mudflat'
  };
  const keys = new Map([
    ['corine_2018_rules_v1', corine], ['corine_2018_draft', corine],
    ['corine_entry_hierarchy_example', { ...corine, 1: 'city', 11: 'residential', 3: 'savanna', 31: 'mixedForest' }],
    ['igbp_modis61_rules_v1', igbp], ['igbp_modis61_draft', igbp],
    ['worldcover_2021_rules_v1', wc], ['nlcd_us_rules_v1', nlcd],
    ['land_dependencies_v1', requests],
    ['CLC', corine], ['IGBP', igbp], ['WC', wc], ['NLCD', nlcd], ['DEP', requests]
  ]);

  const poly = (pts,c) => '<polygon points="'+pts+'" fill="'+c+'"/>';
  const stroke = (d,c,w=1) => '<path d="'+d+'" stroke="'+c+'" stroke-width="'+w+'" stroke-linecap="round" fill="none"/>';
  const ellipse = (x,y,w,h,c) => '<ellipse cx="'+x+'" cy="'+y+'" rx="'+w+'" ry="'+h+'" fill="'+c+'"/>';
  const disk = (x,y,r,c) => ellipse(x,y,r,r,c);
  const rect = (x,y,w,h,c) => '<rect x="'+x+'" y="'+y+'" width="'+w+'" height="'+h+'" fill="'+c+'"/>';
  const shade = r => ellipse(3,1,r*1.1,r*.48,'#142d2852');
  const green = [['#31593b','#50834c','#83aa55'],['#355b37','#6e9c41','#a5bf54'],['#226553','#448859','#79a95d']];
  const amber = [['#984e24','#d78732','#efb644'],['#96512b','#b75927','#df8138'],['#946d26','#cba02d','#f0c644']];
  const pine = [['#19483b','#327458','#60a66a'],['#163b38','#226155','#54906c']];
  const sand = ['#b67653','#f0cb8b','#965b43'];
  const grey = ['#8c867d','#c7c1ae','#6e6862'];

  function face(a,b,c,d,base) {
    return poly('10,71 110,119 110,135 10,87',a)+poly('110,119 210,71 210,87 110,135',b)
      +poly('10,71 110,119 110,125 10,77',c)+poly('110,119 210,71 210,77 110,125',d)
      +poly('10,71 110,23 210,71 110,119',base);
  }
  function tree(h,colors,needle=false,bush=false) {
    const [a,b,c]=colors, r=h*(needle ? .26 : bush ? .91 : .405), cy=bush ? -h*.42 : -h*.69;
    let t=shade(r)+rect(-1.6,-h*.5,3.2,h*.54,'#584730');
    if (needle) {
      for (let j=0;j<3;j++) {
        const w=r*(1-j*.19),base=-h*(.12+j*.21),top=base-w*2.35;
        t+=poly(-w+','+base+' 0,'+top+' '+w+','+base+' 0,'+(base+3),a)
          +poly(-w+','+base+' 0,'+top+' 0,'+(base+3),b)
          +poly(-w+','+base+' 0,'+top+' '+(-w*.54)+','+(base-1),c);
      }
    } else {
      t+=ellipse(0,cy,r,r*.93,a)+ellipse(-.13*r,cy-r*.2,r*.91,r*.81,b)
        +ellipse(-r*.36,cy-r*.46,r*.58,r*.49,c)+disk(r*.46,cy-r*.47,r*.37,b)+disk(-r*.58,cy-r*.16,r*.33,c);
    }
    return t;
  }
  function rock(size,pal) {
    return '<g transform="scale('+size+')">'+shade(10)
      +poly('-10,-3 -5,-11 3,-14 10,-4 3,2 -7,0',pal[0])
      +poly('-10,-3 -5,-11 3,-14 -1,-4',pal[1])+poly('-1,-4 3,-14 10,-4 3,2',pal[2])+'</g>';
  }
  function block(w,h,ridge=false,roof='#bf623a') {
    const hh=w*.48, a=ridge?'#ffebc9':'#d0dbd9', b=ridge?'#d0ac84':'#829795';
    let g=shade(w*1.16)+poly(-w+',0 0,'+hh+' 0,'+(hh-h)+' '+(-w)+','+(-h),a)
      +poly('0,'+hh+' '+w+',0 '+w+','+(-h)+' 0,'+(hh-h),b);
    for (let y=4;y<h-2;y+=6) {
      let windows='';
      for (let x=3;x<w-2;x+=6) {
        for (const side of [-1,1]) {
          windows+='M'+(x*side)+' '+(hh-y-x*.48)+'l'+(3*side)+' -1.4v-3.5l'+(-3*side)+' 1.4Z';
        }
      }
      if (windows) g+='<path d="'+windows+'" fill="#355760"/>';
    }
    if (ridge) {
      const apex=hh*.5-h-w*.39;
      g+=poly('0,'+(hh-h)+' '+w+','+(-h)+' '+w*.5+','+apex,b)
        +poly((-w-1)+','+(-h)+' '+(w*.5)+','+apex+' 0,'+(hh-h)+' '+(-w*.5)+','+(apex-hh),roof)
        +poly((-w*.5)+','+(apex-hh)+' '+(w*.5)+','+apex+' '+(w+1)+','+(-h)+' 0,'+(-h-hh),'#964631')
        +rect(-w*.54,hh*.46-8,4,8,'#614937');
    } else {
      g+=poly(-w+','+(-h)+' 0,'+(-h-hh)+' '+w+','+(-h)+' 0,'+(hh-h),'#f2edda')
        +poly(-w*.6+','+(-h)+' 0,'+(-h-hh*.6)+' '+w*.6+','+(-h)+' 0,'+(hh*.6-h),'#bec8c2');
    }
    return g;
  }
  function draw(scene) {
    // Separate ground marks (patch coordinates) from objects sorted by depth.
    let seed=5591;
    for (const c of scene) seed=seed*31%2147483647+c.charCodeAt(0);
    const rand=()=>(seed=seed*16807%2147483647)/2147483647;
    const pick=arr=>arr[Math.floor(rand()*arr.length)];
    const spot=()=>7+rand()*86;
    const is=(...scenes)=>scenes.includes(scene);
    let color='#9eb86c', ground='';
    const objects=[];
    const place=(u,v,svg)=>{
      const x=110+u-v,y=23+.48*(u+v);
      objects.push({z:u+v,svg:'<g transform="translate('+x+' '+y+')">'+svg+'</g>'});
    };
    function tufts(count,palette,accept=()=>true) {
      // Batch hundreds of short grass strokes into a handful of paths.
      const strokes=palette.map(()=>'');
      for (let i=0;i<count;i++) {
        const u=spot(),v=spot();
        if (!accept(u,v)) continue;
        const x=110+u-v,y=23+.48*(u+v),h=6+rand()*8;
        for (let a=-1;a<=1;a++) {
          const tint=Math.floor(rand()*palette.length);
          strokes[tint]+='M'+x+' '+y+'q'+(a*.9)+' -3 '+(a*h*.4)+' '+(-h*(.6+rand()*.45));
        }
      }
      objects.push({z:0,svg:strokes.map((line,i)=>stroke(line,palette[i],2.2)).join('')});
    }

    // Water, shores and low-lying ground.
    const water=is('water','sea','lake','lagoon','estuary','port','mangrove');
    if (water) {
      color=is('sea','port')?'#337eaa':is('mangrove','lagoon')?'#4c9fa6':'#539bbe';
      for (let y=3;y<98;y+=6) {
        ground+=stroke('M2 '+y+'q20 -4 40 0t56 0',pick(['#ffffff32','#11496b14']),2.8);
      }
      for (let i=0;i<38;i++) {
        const u=spot(),v=spot();
        ground+=stroke('M'+u+' '+(v+2)+'l5 -5',pick(['#bde6df','#82baca','#4d8faf','#3585ac']),1.7);
      }
      if (is('lake','lagoon','estuary')) {
        const bank=is('lake')?'#8fac73':'#e0ca9a';
        ground+=poly('0,0 100,0 100,7 69,10 38,5 12,25 5,57 0,62',bank);
        if (is('lagoon')) ground+=stroke('M12 95 Q24 55 64 68 T96 54',bank,8);
        if (is('estuary')) ground+=poly('100,0 100,68 77,51 35,41 2,42 2,30 69,30 87,22 100,15','#8bbe82');
      }
      if (is('mangrove')) {
        for (let i=0;i<20;i++) place(spot(),spot(),stroke('M-7 0L0 -9 6 1','#6b5030',2)+tree(17+rand()*9,pick(green)));
      }
    }
    if (is('ice')) {
      color='#dfeff0';
      for (const [u,v,k] of [[45,23,.81],[32,58,.93],[60,47,1.26],[79,52,.78],[54,79,.62]]) {
        place(u,v,'<g transform="scale('+k+')">'+poly('-39,3 -4,-38 33,3 -2,12','#85aebb')
          +poly('-39,3 -4,-38 -7,-8 -2,12','#bdd8e0')+poly('-39,3 -4,-38 6,-26 -13,-10 -15,-13','#fffefa')
          +poly('-4,-38 6,-26 18,-15 7,-19 1,-14','#d9ecee')+poly('-2,12 16,-1 33,3 10,8','#7399ab')+'</g>');
      }
    }
    if (is('river','wetWood','marsh','peat','saltMarsh','mudflat')) {
      color=is('peat')?'#906948':is('mudflat')?'#baa784':is('saltMarsh')?'#b8b969':'#91ac66';
      const bend='M14 0C14 26 75 29 54 52S66 74 84 100';
      const width=is('river')?33:is('peat')?11:23;
      ground+='<g stroke-linecap="butt"><path stroke="#488b95" fill="none" stroke-width="'+width+'" d="'+bend+'"/>'
        + '<path stroke="#8ac4c6" fill="none" stroke-width="'+(width-6)+'" d="'+bend+'"/></g>';
      if (is('mudflat','saltMarsh')) ground+=rect(0,79,100,21,'#78b6bc');
      if (!is('river','mudflat')) tufts(95,['#356d4e','#91a841','#c3cb6a'],(u,v)=>Math.abs(u-v)>25);
      if (is('wetWood')) for (const [x,y] of [[12,43],[10,70],[36,86],[23,68],[80,30],[88,21],[70,48],[55,15],[86,59]]) {
        place(x,y,tree(23+rand()*10,pick(green)));
      }
    }

    // Settlement, transport and industrial land.
    const built=is('city','industry','construction','roads','airport','residential','suburb');
    if (is('openSpace','park')) {
      const route='M4 86 C 72 106 40 17 96 15';
      ground+=stroke('M17 2Q-3 50 61 47T86 98','#dfe1ab',4)+stroke(route,'#e7dfbc',12)
        +stroke(route,'#8e9a8d',9)+stroke(route,'#fff4c4');
      if (is('openSpace')) place(31,35,block(20,12,true));
      else ground+=ellipse(31,34,14,20,'#5eabc4');
      for (const [u,v] of [[6,32],[17,56],[81,75],[89,45],[93,64],[56,13],[25,70],[80,91],[68,80]]) {
        place(u,v,tree(15+rand()*9,pick(green)));
      }
    }
    if (is('sport')) {
      ground+=rect(8,12,84,76,'#b36b43')+rect(14,18,72,64,'#ebeed3')+rect(16,20,68,60,'#72ad68')
        +stroke('M50 20V80','#ebeed3',2)+'<circle cx="50" cy="50" r="13" fill="none" stroke="#ebeed3" stroke-width="2"/>';
      for (const x of [18,43,68]) place(x,7,block(11,10));
    }
    if (is('suburb','residential','city','industry','roads')) {
      const size=is('suburb')?13:18;
      color=is('city','industry')?'#adb5b1':'#9aba71';
      for (const p of ['M50 0V100','M0 50H100']) {
        for (const [w,c] of [[size+5,'#e1ddc2'],[size,'#747f7c'],[1.2,'#d7d0ac']]) {
          ground+='<path d="'+p+'" stroke="'+c+'" stroke-width="'+w+'"/>';
        }
      }
      for (const y of [20,80]) for (const x of [20,80]) {
        if (is('roads')) continue;
        ground+=rect(x-18,y-18,36,36,is('city','industry')?'#dadcd2':'#bdd483');
        if (is('suburb')) {
          if (x!==80||y!==80) place(x,y,block(22,13,true));
          for (let i=0;i<3;i++) place(x+pick([-14,14]),y+(i-1)*14,tree(rand()*6+14,pick(green)));
        } else if (is('residential')) {
          for (const z of [-8,8]) place(x+z,y,block(15.7,15+rand()*6,true,pick(['#bf623a','#b8583b','#cc7147'])));
          place(x-11,y+17,tree(14,pick(green)));
        } else if (is('industry')) {
          place(x,y,block(28,11));
        } else {
          place(x-6,y-3,block(23,x===y?30:49));
          place(x+11,y+7,block(14,17+rand()*14));
        }
      }
    }
    if (is('airport')) {
      ground+=rect(0,40,100,23,'#586365')+rect(36,5,12,90,'#606c6c')+rect(0,70,100,7,'#879489');
      for (let x=2;x<100;x+=10) ground+=rect(x,50,5,2,'#fffbd9');
      place(19,22,block(18,9)); place(9,83,block(9,22));
    }
    if (is('port')) {
      ground+=rect(0,0,45,100,'#b7b7aa');
      for (const y of [18,50,82]) {
        ground+=rect(38,y-4,46,9,'#b49a7c');
        place(18,y,block(19,11));
      }
    }
    if (is('construction')) {
      color='#c8ad89';
      ground+=rect(15,9,65,57,'#bfc1b6')+rect(19,14,56,48,'#a59575');
      place(50,44,block(34,8));
      place(33,50,stroke('M0 0V-45M-12 -40H55L0 -45Z M43 -40V-22','#ba671a',3));
    }

    // Managed plots and mixtures. Keep rows and tree canopies visually distinct.
    if (is('pasture')) {
      for (let x=0;x<100;x+=10) ground+=rect(x,0,6,100,'#d2da84');
      ground+=rect(0,43,100,6,'#e0c775');
      for (const [x,y] of [[12,30],[34,30],[76,77],[83,29],[46,68]]) {
        place(x,y,shade(11)+poly('-9,-9 3,-14 9,-3 -3,1','#c08539')+ellipse(4,-8,6,7,'#f3d87a')+disk(4,-8,3.7,'#e7ae4c'));
      }
    }
    if (is('rice','salines')) {
      color=is('salines')?'#f5edd6':'#b0a65e';
      for (const x of [3,52]) for (const y of [3,52]) {
        ground+=rect(x,y,45,45,is('rice')?'#81af9f':pick(['#b9d9cf','#d99c99','#94baca']));
        if (is('rice')) for (let i=3;i<44;i+=6) ground+=rect(x+i,y,3,45,'#739b42');
      }
    }
    if (is('crops','irrigated','mixedCrops','mosaic','farmWood','agroforestry','vineyard','orchard','olive')) {
      color=is('vineyard','olive')?'#c5b064':'#b59654';
      const colors=['#739443','#cb8c49','#94b757','#d7bb65'];
      if (is('mosaic','farmWood')) {
        for (let i=0;i<6;i++) {
          const x=(i%3)*33,y=i<3?0:51;
          ground+=rect(x,y,31,49,colors[i%4]);
          for (let offset=4;offset<30;offset+=5) {
            ground+=i%2===0 ? rect(x+offset,y,2,49,'#344a2a57') : rect(x,y+offset*1.6,31,3,'#344a2a57');
          }
        }
        if (is('farmWood')) {
          ground+=rect(65,0,35,100,'#829954');
          for (let i=0;i<10;i++) place(69+rand()*22,spot(),tree(18+rand()*8,pick(green)));
        }
      } else {
        for (let i=0;i<4;i++) {
          const x=i*25;
          if (!is('vineyard','olive','orchard')&&(!is('mixedCrops')||i<2)) ground+=rect(x,0,24,100,colors[i]);
          for (let d=1;d<24;d+=6) ground+=rect(x+d,0,2.4,100,'#344a2a57');
        }
        ground+=rect(0,60,100,5,is('irrigated')?'#5eaacf':'#e3c182');
        if (is('irrigated')) for (const x of [0,24,48,72,96]) ground+=rect(x,0,4,100,'#8bd2d5');
        if (is('vineyard','orchard','mixedCrops','olive','agroforestry')) {
          const rows=is('agroforestry')?[14,76]:is('mixedCrops')?[62,87]:[13,38,63,88];
          for (const x of rows) for (const y of [10,33,54,76,94]) {
            if (is('vineyard')) {
              place(x,y,tree(10,green[0],false,true)+disk(-4,-6,2,'#763977'));
            } else {
              const olive=['#626d4e','#8d9f71','#b4c894'];
              const crown=tree(is('agroforestry')?25:20,is('olive')?olive:pick(green));
              const fruit=disk(-4,-11,2,'#e47833')+disk(3,-16,2,'#cf4721');
              place(x,y,crown+(is('olive','agroforestry')?'':fruit));
            }
          }
        }
      }
    }

    // Forest physiognomy, grass and sparse cover.
    if (is('conifer','broadleaf','larch','mixedForest','deciduous')) {
      for (let i=0;i<5;i++) for (let j=0;j<5;j++) {
        const needle=is('conifer','larch')||is('mixedForest')&&rand()<.52;
        const palette=is('larch')?amber:is('broadleaf')?green:needle?pine:[...amber,...green];
        place(9+i*20+rand()*7,7+j*20+rand()*7,tree(21+rand()*13,pick(palette),needle));
      }
    }
    if (is('savanna','woodySavanna','grass','sedge','regrowth')) {
      color=is('sedge','regrowth')?'#aebf65':'#ddc370';
      tufts(60,is('sedge','regrowth')?['#7c9031','#84a845','#f7de8a']:['#a77328','#b99b37','#f5e4a6']);
      if (is('sedge')) for (let i=0;i<20;i++) place(spot(),spot(),disk(0,-8,1.9,'#fff8d2'));
      if (is('savanna','woodySavanna')) {
        const trees=is('woodySavanna')?11:4;
        for (let i=0;i<trees;i++) place(spot(),spot(),tree(22+rand()*8,pick(green)));
      }
      if (is('regrowth')) {
        for (let i=0;i<24;i++) place(spot(),spot(),tree(7+rand()*8,pick(green),false,true));
        for (let i=0;i<5;i++) place(spot(),spot(),tree(16+rand()*9,pick(pine),true));
      }
    }
    if (is('dwarf','heath','shrubs','openShrubs','lichen','moss','cryptogams')) {
      color=is('moss')?'#6f9e53':is('lichen','cryptogams')?'#b6b396':'#b0ac65';
      const count=is('openShrubs')?13:32;
      for (let i=0;i<count;i++) {
        const u=spot(),v=spot();
        if (is('lichen')||is('cryptogams')&&i%2===0) {
          place(u,v,rock(.48+rand()*.84,pick([['#8f9179','#e4dfb2','#727361'],['#858578','#c1cc9a','#989e62']])));
        } else {
          const heath=['#67384e','#915177','#d4a0b9'];
          const moss=['#4a712b','#79a63b','#a5c958'];
          const colors=is('heath')&&i%2===0?heath:is('moss','cryptogams')?moss:pick(is('dwarf')?[...green,...amber]:green);
          const height=is('shrubs','openShrubs')?10+rand()*9:is('dwarf')?5+rand()*5:6+rand()*8;
          place(u,v,tree(height,colors,false,true));
        }
      }
    }
    const mineral=is('barren','rock','sparse','sand','waste','quarry','burn');
    if (mineral) {
      color=is('rock','waste')?'#b4a792':is('sand')?'#e7d29e':is('burn')?'#725743':'#deb586';
      if (is('sand')) {
        for (let y=5;y<99;y+=9) ground+=stroke('M2 '+y+'q24 -7 48 0t48 0','#fff0bc',3);
      } else if (is('quarry')) {
        for (let i=0;i<4;i++) ground+=ellipse(50,50,45-i*10,41-i*9,['#af7452','#ca9460','#9c654b','#855b4b'][i]);
      } else if (is('burn')) {
        for (let i=0;i<18;i++) place(spot(),spot(),stroke('M0 0V-21M0 -9L-6 -15M0 -13L5 -18','#302f29',2.4));
      } else {
        for (let i=0;i<27;i++) {
          const palette=is('barren','sparse')?sand:is('waste')?pick([grey,sand,green[0]]):grey;
          const size=is('sparse') ? .35+rand()*.44 : .5+rand()**3*1.8;
          place(spot(),spot(),rock(size,palette));
        }
        if (is('sparse')) for (let i=0;i<5;i++) place(spot(),spot(),tree(7,pick(green),false,true));
      }
    }

    // Unknown identifiers share one neutral gridded patch.
    if (is('unknown')) {
      color='#d5dad6';
      for (let x=25;x<100;x+=25) ground+=rect(x,0,1.5,100,'#a5b2ab')+rect(0,x,100,1.5,'#a5b2ab');
    }
    const base=water ? face('#327699','#205e7b','#4a89aa','#337199',color)
      : is('ice') ? face('#98ceda','#5590ad','#b4dde4','#88b8cc',color)
      : built||is('unknown') ? face('#92918b','#61706d','#7c8a83','#606f6b',color)
      : face('#b18a5c','#856645',mineral?'#d49a62':'#869351',mineral?'#ac7552':'#546d3d',color);
    const surface='<g transform="matrix(1 .48 -1 .48 110 23)">'+ground+'</g>';
    const overlay=objects.sort((a,b)=>a.z-b.z).map(x=>x.svg).join('');
    return '<svg class="tileart" viewBox="0 0 220 140" aria-hidden="true" focusable="false">'
      +(base+surface+overlay).replace(/(\d+\.\d)\d+/g,'$1')+'</svg>';
  }

  const images=new Map();
  return (catalogId,code)=>{
    const entries=keys.get(catalogId);
    const valid=typeof code==='string'||Number.isInteger(code);
    const scene=entries&&valid&&Object.hasOwn(entries,code)?entries[code]:'unknown';
    if (!images.has(scene)) images.set(scene,draw(scene));
    return images.get(scene);
  };
})();

export function terrain(catalogId, code) {
  return terrainImages(catalogId, code);
}
