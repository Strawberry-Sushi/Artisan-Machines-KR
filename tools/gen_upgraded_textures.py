#makes <texture>_upgraded.png for every machine from the old society upgraded models
#for each face, finds where the old normal texture sits on the current texture (any flip or rotation)
#then copies only the pixels the old upgraded texture changes, so edits to the current textures are kept
#run from anywhere: python tools/gen_upgraded_textures.py

import json
import os

from PIL import Image

root = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources')
cur_models = os.path.join(root, 'assets', 'artisan_machines', 'models', 'block')
cur_textures = os.path.join(root, 'assets', 'artisan_machines', 'textures', 'block')
old_models = os.path.join(root, 'old', 'society', 'models', 'block', 'kubejs')
old_textures = os.path.join(root, 'old', 'society', 'textures', 'block')

states = ['idle', 'working', 'harvestable']


def default(m):
    return {
        'normal': {'idle': f'{m}/{m}_off', 'working': f'{m}/{m}', 'harvestable': f'{m}/{m}_done'},
        'upgraded': {'idle': f'{m}/{m}_off_upgraded', 'working': f'{m}/{m}_upgraded', 'harvestable': f'{m}/{m}_done_upgraded'},
    }


def same_for_all(normal, upgraded):
    return {'normal': {s: normal for s in states}, 'upgraded': {s: upgraded for s in states}}


machines = {
    'aging_cask': default('aging_cask'),
    'ancient_cask': default('ancient_cask'),
    'wine_keg': default('wine_keg'),
    'cheese_press': default('cheese_press'),
    'crystalarium': default('crystalarium'),
    'dehydrator': default('dehydrator'),
    'fish_smoker': default('fish_smoker'),
    'loom': default('loom'),
    'mayonnaise_machine': default('mayonnaise_machine'),
    'recycling_machine': default('recycling_machine'),
    'seed_maker': default('seed_maker'),
    'bait_maker': default('bait_maker'),
    'preserves_jar': same_for_all('preserves_jar_base', 'preserves_jar_base_upgraded'),
    'deluxe_worm_farm': same_for_all('deluxe_worm_farm_base', 'deluxe_worm_farm_base_upgraded'),
}

#old upgraded models that point at the wrong texture
texture_swaps = {
    'bait_maker': {
        'society:block/bait_maker_off': 'society:block/bait_make_upgraded_off',
        'society:block/bait_maker': 'society:block/bait_make_upgraded_working',
        'society:block/bait_maker_done': 'society:block/bait_make_upgraded_done',
    },
}

#old normal models that point at upgraded textures
normal_swaps = {
    'aging_cask': {'society:block/aging_cask_upgraded': 'society:block/aging_cask'},
    'wine_keg': {'society:block/wine_keg_upgraded': 'society:block/wine_keg'},
    'mayonnaise_machine': {'society:block/mayonnaise_machine_done_upgraded': 'society:block/mayonnaise_machine_done'},
}

#flips and rotations tried for each face
transforms = [
    [],
    [Image.FLIP_LEFT_RIGHT],
    [Image.FLIP_TOP_BOTTOM],
    [Image.ROTATE_180],
    [Image.ROTATE_90],
    [Image.ROTATE_270],
    [Image.TRANSPOSE],
    [Image.TRANSVERSE],
]


def load(path):
    with open(path) as f:
        return json.load(f)


def texture_path(name):
    if name.startswith('society:block/'):
        return os.path.join(old_textures, *name[len('society:block/'):].split('/')) + '.png'
    if name.startswith('artisan_machines:block/'):
        return os.path.join(cur_textures, *name[len('artisan_machines:block/'):].split('/')) + '.png'
    return None


def resolve(textures, ref):
    while ref.startswith('#'):
        ref = textures.get(ref[1:], '')
    return ref


def box_of(img, uv):
    w, h = img.size
    u1, v1, u2, v2 = uv
    return round(min(u1, u2) * w / 16), round(min(v1, v2) * h / 16), round(max(u1, u2) * w / 16), round(max(v1, v2) * h / 16)


def crop_face(model, face, swaps):
    #raw pixels of a face, no flips applied
    if 'uv' not in face:
        return None
    name = resolve(model.get('textures', {}), face.get('texture', ''))
    name = swaps.get(name, name)
    path = texture_path(name)
    if path is None or not os.path.exists(path):
        print('   missing texture', name)
        return None
    img = Image.open(path).convert('RGBA')
    box = box_of(img, face['uv'])
    if box[2] <= box[0] or box[3] <= box[1]:
        return None
    return img.crop(box)


def apply(img, steps, size):
    for t in steps:
        img = img.transpose(t)
    if img.size != size:
        img = img.resize(size, Image.NEAREST)
    return img


def matching(a, b):
    pa = a.load()
    pb = b.load()
    return sum(1 for x in range(a.size[0]) for y in range(a.size[1]) if pa[x, y] == pb[x, y])


def element_key(e):
    return json.dumps([e['from'], e['to'], e.get('rotation')], sort_keys=True)


def pair_elements(cur_model, old_model):
    old_els = {}
    for e in old_model.get('elements', []):
        old_els.setdefault(element_key(e), []).append(e)
    pairs = []
    for e in cur_model.get('elements', []):
        matches = old_els.get(element_key(e))
        if matches:
            pairs.append((e, matches.pop(0)))
        else:
            pairs.append((e, None))
    return pairs


def upgrade(cur_model, cur_texture, cur_img, normal, upgraded, n_swaps, u_swaps):
    out = cur_img.copy()
    faces = 0
    partial = 0
    new_parts = 0
    up_pairs = dict((id(c), u) for c, u in pair_elements(cur_model, upgraded))
    for e, old_e in pair_elements(cur_model, normal):
        up_e = up_pairs.get(id(e))
        if old_e is None or up_e is None:
            new_parts += 1
            continue
        for side, face in e.get('faces', {}).items():
            if 'uv' not in face:
                continue
            if resolve(cur_model['textures'], face.get('texture', '')) != cur_texture:
                continue
            n = crop_face(normal, old_e['faces'].get(side, {}), n_swaps)
            u = crop_face(upgraded, up_e['faces'].get(side, {}), u_swaps)
            if n is None or u is None:
                continue
            box = box_of(out, face['uv'])
            if box[2] <= box[0] or box[3] <= box[1]:
                continue
            target = out.crop(box)

            #orientation that best matches the current texture
            best = None
            best_score = -1
            for steps in transforms:
                t = apply(n, steps, target.size)
                score = matching(t, target)
                if score > best_score:
                    best = steps
                    best_score = score
            faces += 1
            if best_score < target.size[0] * target.size[1]:
                partial += 1

            #copy only the pixels the upgrade changes
            tn = apply(n, best, target.size).load()
            tu = apply(u, best, target.size).load()
            po = out.load()
            for x in range(target.size[0]):
                for y in range(target.size[1]):
                    if tn[x, y] != tu[x, y]:
                        po[box[0] + x, box[1] + y] = tu[x, y]
    return out, faces, partial, new_parts


for m, cfg in machines.items():
    for s in states:
        cur_model = load(os.path.join(cur_models, f'{m}_{s}.json'))
        textures = [v for k, v in cur_model['textures'].items() if k != 'particle' and not v.startswith('#')]
        for cur_texture in textures:
            path = texture_path(cur_texture)
            if not os.path.exists(path):
                print(f'{m}_{s}: texture {cur_texture} is missing, skipped')
                continue
            cur_img = Image.open(path).convert('RGBA')
            name = os.path.basename(path)[:-4]

            normal = load(os.path.join(old_models, cfg['normal'][s] + '.json'))
            upgraded = load(os.path.join(old_models, cfg['upgraded'][s] + '.json'))
            result, faces, partial, new_parts = upgrade(cur_model, cur_texture, cur_img, normal, upgraded, normal_swaps.get(m, {}), texture_swaps.get(m, {}))

            note = f'{faces} faces'
            if partial:
                note += f', {partial} differ from the old texture'
            if new_parts:
                note += f', {new_parts} parts not in the old model'

            out = os.path.join(cur_textures, name + '_upgraded.png')
            if result.tobytes() == cur_img.tobytes():
                if os.path.exists(out):
                    os.remove(out)
                print(f'{name}: skipped, same as normal ({note})')
            else:
                result.save(out)
                print(f'{name}: wrote {os.path.basename(out)} ({note})')


#charging rod, the upgraded rod has extra rings so it gets its own models
#parts that match the current model keep its faces, new parts use the old ring textures
ring_textures = {
    'society:block/copper_ring': 'charging_rod_ring',
    'society:block/copper_ring_on': 'charging_rod_ring_on',
    'society:block/copper_ring_outline': 'charging_rod_ring_outline',
    'society:block/copper_ring_outline_done': 'charging_rod_ring_outline_done',
}

for old_name, new_name in ring_textures.items():
    Image.open(texture_path(old_name)).save(os.path.join(cur_textures, new_name + '.png'))

for s, old in [('idle', 'charging_rod_upgraded_off'), ('working', 'charging_rod_upgraded'), ('harvestable', 'charging_rod_upgraded_done')]:
    cur_model = load(os.path.join(cur_models, f'charging_rod_{s}.json'))
    upgraded = load(os.path.join(old_models, old + '.json'))

    cur_els = {}
    for e in cur_model['elements']:
        cur_els.setdefault(element_key(e), []).append(e)

    textures = dict(cur_model['textures'])
    elements = []
    for e in upgraded['elements']:
        matches = cur_els.get(element_key(e))
        if matches:
            elements.append(matches.pop(0))
            continue
        e = json.loads(json.dumps(e))
        for face in e['faces'].values():
            name = resolve(upgraded['textures'], face['texture'])
            key = ring_textures[name]
            textures[key] = 'artisan_machines:block/' + key
            face['texture'] = '#' + key
        elements.append(e)

    model = dict(cur_model)
    model['textures'] = textures
    model['elements'] = elements
    with open(os.path.join(cur_models, f'charging_rod_{s}_upgraded.json'), 'w', newline='\r\n') as f:
        f.write(json.dumps(model, indent='\t') + '\n')
    print(f'charging_rod_{s}: wrote charging_rod_{s}_upgraded.json ({len(elements)} parts)')
