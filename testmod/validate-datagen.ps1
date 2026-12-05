$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$base = Join-Path $root 'testmod/src/generated/resources'
$script:pass = 0
$script:fail = 0

function Check($name, $condition) {
    if ($condition) {
        $script:pass++
        Write-Output "PASS $name"
    } else {
        $script:fail++
        Write-Output "FAIL $name"
    }
}

function FileExists($relative) {
    Test-Path (Join-Path $base $relative)
}

function ReadJson($relative) {
    Get-Content (Join-Path $base $relative) -Raw | ConvertFrom-Json
}

$files = @(
    'assets/testmod/lang/en_us.json',
    'assets/testmod/lang/zh_cn.json',
    'assets/testmod/lang/ja_jp.json',
    'assets/testmod/models/item/ruby.json',
    'assets/testmod/models/item/ruby_apple.json',
    'assets/testmod/models/item/ruby_sword.json',
    'assets/testmod/models/item/ruby_sword_field.json',
    'assets/testmod/models/item/ruby_wrapped.json',
    'assets/testmod/models/item/ruby_copied.json',
    'assets/testmod/models/item/ruby_animated.json',
    'assets/testmod/models/item/ruby_cow_spawn_egg.json',
    'assets/testmod/models/item/ruby_stairs.json',
    'assets/testmod/models/item/ruby_slab.json',
    'assets/testmod/models/item/ruby_fence.json',
    'assets/testmod/blockstates/ruby_block.json',
    'assets/testmod/blockstates/ruby_stairs.json',
    'assets/testmod/blockstates/ruby_slab.json',
    'assets/testmod/blockstates/ruby_fence.json',
    'assets/testmod/models/block/ruby_block.json',
    'assets/testmod/models/block/ruby_stairs.json',
    'assets/testmod/models/block/ruby_stairs_inner.json',
    'assets/testmod/models/block/ruby_stairs_outer.json',
    'assets/testmod/models/block/ruby_slab.json',
    'assets/testmod/models/block/ruby_slab_top.json',
    'assets/testmod/models/block/ruby_slab_double.json',
    'assets/testmod/models/block/ruby_fence_post.json',
    'assets/testmod/models/block/ruby_fence_side.json',
    'assets/testmod/models/block/ruby_fence_inventory.json',
    'assets/testmod/textures/item/ruby_copied.png',
    'assets/testmod/textures/item/ruby_animated.png',
    'assets/testmod/textures/item/ruby_animated.png.mcmeta',
    'data/testmod/recipe/ruby.json',
    'data/testmod/recipe/ruby_block.json',
    'data/testmod/recipe/redstone_from_ruby_smelting.json',
    'data/testmod/recipe/apple_from_ruby_apple_smoking.json',
    'data/testmod/recipe/ruby_slab_from_ruby_block_stonecutting.json',
    'data/testmod/recipe/ruby_stairs_from_ruby_block_stonecutting.json',
    'data/testmod/advancement/recipes/misc/ruby.json',
    'data/testmod/advancement/recipes/misc/ruby_block.json',
    'data/testmod/advancement/recipes/misc/redstone_from_ruby_smelting.json',
    'data/testmod/advancement/recipes/misc/apple_from_ruby_apple_smoking.json',
    'data/testmod/advancement/recipes/misc/ruby_slab_from_ruby_block_stonecutting.json',
    'data/testmod/advancement/recipes/misc/ruby_stairs_from_ruby_block_stonecutting.json',
    'data/c/tags/item/gems/ruby.json',
    'data/c/tags/item/storage_blocks/ruby.json',
    'data/c/tags/block/storage_blocks/ruby.json',
    'data/c/tags/item/gems.json',
    'data/testmod/tags/block/ruby_blocks.json',
    'data/neoforge/data_maps/item/furnace_fuels.json',
    'data/neoforge/data_maps/item/compostables.json'
)

foreach ($file in $files) {
    Check "file:$file" (FileExists $file)
}

$en = ReadJson 'assets/testmod/lang/en_us.json'
$zh = ReadJson 'assets/testmod/lang/zh_cn.json'
$ja = ReadJson 'assets/testmod/lang/ja_jp.json'
Check 'lang:en item.ruby' ($en.'item.testmod.ruby' -eq 'Ruby')
Check 'lang:en block.ruby_block' ($en.'block.testmod.ruby_block' -eq 'Block of Ruby')
Check 'lang:en entity.ruby_cow' ($en.'entity.testmod.ruby_cow' -eq 'Ruby Cow')
Check 'lang:en spawn_egg' ($en.'item.testmod.ruby_cow_spawn_egg' -eq 'Ruby Cow Spawn Egg')
Check 'lang:en wrapped' ($en.'item.testmod.ruby_wrapped' -eq 'Wrapped Ruby')
Check 'lang:en stairs/slab/fence' (
    $en.'block.testmod.ruby_stairs' -eq 'Ruby Stairs' -and
    $en.'block.testmod.ruby_slab' -eq 'Ruby Slab' -and
    $en.'block.testmod.ruby_fence' -eq 'Ruby Fence')
Check 'lang:zh item.ruby' ($zh.'item.testmod.ruby' -eq '红宝石')
Check 'lang:ja item.ruby' ($ja.'item.testmod.ruby' -eq 'ルビー')
Check 'lang:en tooltip mana' ($en.'tooltip.testmod.mana' -eq 'Mana')
Check 'lang:zh tooltip weapon' ($zh.'tooltip.testmod.weapon' -eq 'AnnoLib 武器')

$stairs = ReadJson 'assets/testmod/blockstates/ruby_stairs.json'
$slab = ReadJson 'assets/testmod/blockstates/ruby_slab.json'
$fence = ReadJson 'assets/testmod/blockstates/ruby_fence.json'
$stairModels = ($stairs.variants.PSObject.Properties.Value.model -join ',')
Check 'blockstate:stairs' ($stairModels -match 'ruby_stairs_inner' -and $stairModels -match 'ruby_stairs_outer')
Check 'blockstate:slab' (
    $slab.variants.'type=bottom'.model -eq 'testmod:block/ruby_slab' -and
    $slab.variants.'type=top'.model -eq 'testmod:block/ruby_slab_top' -and
    $slab.variants.'type=double'.model -eq 'testmod:block/ruby_slab_double')
Check 'blockstate:fence multipart' ($fence.multipart.Count -ge 5)

$fenceItem = ReadJson 'assets/testmod/models/item/ruby_fence.json'
$eggItem = ReadJson 'assets/testmod/models/item/ruby_cow_spawn_egg.json'
Check 'item model:fence inventory parent' ($fenceItem.parent -eq 'testmod:block/ruby_fence_inventory')
Check 'item model:spawn egg parent' ($eggItem.parent -eq 'minecraft:item/template_spawn_egg')

Add-Type -AssemblyName System.Drawing
$staticSource = Join-Path $root 'testmod/src/main/resources/assets/testmod/textures/item/ruby.png'
$staticGenerated = Join-Path $base 'assets/testmod/textures/item/ruby_copied.png'
Check 'texture:static copied' ((Get-FileHash $staticSource).Hash -eq (Get-FileHash $staticGenerated).Hash)
$animatedPath = Join-Path $base 'assets/testmod/textures/item/ruby_animated.png'
$animatedImage = [System.Drawing.Image]::FromFile($animatedPath)
Check 'texture:animated size' ($animatedImage.Width -eq 16 -and $animatedImage.Height -eq 32)
$animatedImage.Dispose()
$animatedMeta = ReadJson 'assets/testmod/textures/item/ruby_animated.png.mcmeta'
Check 'texture:animated mcmeta' (
    $animatedMeta.animation.frametime -eq 10 -and
    ($animatedMeta.animation.frames -join ',') -eq '0,1')

$shaped = ReadJson 'data/testmod/recipe/ruby_block.json'
$shapeless = ReadJson 'data/testmod/recipe/ruby.json'
$smelting = ReadJson 'data/testmod/recipe/redstone_from_ruby_smelting.json'
$smoking = ReadJson 'data/testmod/recipe/apple_from_ruby_apple_smoking.json'
$stonecuttingSlab = ReadJson 'data/testmod/recipe/ruby_slab_from_ruby_block_stonecutting.json'
$stonecuttingStairs = ReadJson 'data/testmod/recipe/ruby_stairs_from_ruby_block_stonecutting.json'
Check 'recipe:shapeless' ($shapeless.type -eq 'minecraft:crafting_shapeless' -and $shapeless.result.count -eq 9)
Check 'recipe:shaped' ($shaped.type -eq 'minecraft:crafting_shaped' -and ($shaped.pattern -join '') -eq '#########')
Check 'recipe:smelting' (
    $smelting.type -eq 'minecraft:smelting' -and
    $smelting.cookingtime -eq 200 -and
    $smelting.experience -eq 0.7 -and
    $smelting.result.id -eq 'minecraft:redstone')
Check 'recipe:smoking' (
    $smoking.type -eq 'minecraft:smoking' -and
    $smoking.cookingtime -eq 100 -and
    $smoking.experience -eq 0.35 -and
    $smoking.result.id -eq 'minecraft:apple')
Check 'recipe:stonecutting slab' (
    $stonecuttingSlab.type -eq 'minecraft:stonecutting' -and
    $stonecuttingSlab.result.id -eq 'testmod:ruby_slab' -and
    $stonecuttingSlab.result.count -eq 2)
Check 'recipe:stonecutting stairs' (
    $stonecuttingStairs.type -eq 'minecraft:stonecutting' -and
    $stonecuttingStairs.result.id -eq 'testmod:ruby_stairs')

$gems = ReadJson 'data/c/tags/item/gems.json'
Check 'tag:gems targets' (($gems.values -contains 'minecraft:diamond') -and ($gems.values -contains 'minecraft:emerald'))
$rubyBlocks = ReadJson 'data/testmod/tags/block/ruby_blocks.json'
Check 'tag:block target' ($rubyBlocks.values -contains 'testmod:ruby_block')

$fuel = ReadJson 'data/neoforge/data_maps/item/furnace_fuels.json'
$compost = ReadJson 'data/neoforge/data_maps/item/compostables.json'
Check 'data map:fuel' ($fuel.values.'testmod:ruby'.burn_time -eq 1600)
Check 'data map:compost' (
    $compost.values.'testmod:ruby_apple'.chance -eq 0.65 -and
    $compost.values.'testmod:ruby_apple'.can_villager_compost -eq $true)

Write-Output '---'
Write-Output "DATAGEN AUDIT: $script:pass passed, $script:fail failed"
if ($script:fail -gt 0) {
    exit 1
}
